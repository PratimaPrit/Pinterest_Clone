// import { Component, OnInit } from '@angular/core';
// import { PinService, Pin } from '../services/pin.service';

// @Component({
//   selector: 'app-home',
//   templateUrl: './home.component.html',
//   styleUrls: ['./home.component.css']
// })
// export class HomeComponent implements OnInit {
//   pins: Pin[] = [];
//   loading = false;

//   constructor(private pinService: PinService) { }

//   ngOnInit(): void {
//     this.loadPins();
//   }

//   loadPins() {
//     this.loading = true;
//     this.pinService.getPublicFeed().subscribe({
//       next: (res) => {
//         if (res.success && res.data && res.data.content) {
//           this.pins = res.data.content;
//         }
//         this.loading = false;
//       },
//       error: (err) => {
//         console.error(err);
//         this.loading = false;
//       }
//     });
//   }
// }


import { Component, OnInit } from '@angular/core';
import { forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { PinService, Pin } from '../services/pin.service';
import { AdsService } from '../services/ads.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {
  pins: Pin[] = [];
  loading = false;

  constructor(
    private pinService: PinService,
    private adsService: AdsService
  ) { }

  ngOnInit(): void {
    this.loadPins();
  }

  loadPins() {
    this.loading = true;
    
    // Load both regular pins and sponsored pins in parallel
    forkJoin({
      regularPins: this.pinService.getPublicFeed().pipe(
        catchError(() => of({ success: false, data: { content: [] } }))
      ),
      sponsoredPins: this.adsService.getSponsoredPins(0, 10).pipe(
        catchError(() => of({ success: false, data: { content: [] } }))
      )
    }).subscribe({
      next: ({ regularPins, sponsoredPins }) => {
        console.log('Regular Pins Response:', regularPins);
        console.log('Sponsored Pins Response:', sponsoredPins);
        
        // Extract regular pins
        let regularPinsList: Pin[] = [];
        if (regularPins.success && regularPins.data) {
          if (Array.isArray(regularPins.data.content)) {
            regularPinsList = regularPins.data.content;
          } else if (Array.isArray(regularPins.data)) {
            regularPinsList = regularPins.data as Pin[];
          }
        }
        
        // Extract sponsored pins and enrich with pin details
        const sponsoredPinsList = sponsoredPins.success && sponsoredPins.data?.content 
          ? sponsoredPins.data.content 
          : [];
        
        if (sponsoredPinsList.length > 0) {
          // Fetch pin details for each sponsored pin
          const pinRequests = sponsoredPinsList.map((sp: any) =>
            this.pinService.getPin(sp.pinId).pipe(
              map(pinRes => ({
                ...pinRes.data,
                id: sp.pinId,
                isSponsored: true,
                sponsorName: sp.businessName || 'Sponsored'
              } as Pin)),
              catchError(() => of({
                id: sp.pinId,
                title: 'Sponsored Pin',
                imageUrl: '',
                isSponsored: true
              } as Pin))
            )
          );
          
          forkJoin(pinRequests).subscribe({
            next: (enrichedSponsoredPins: Pin[]) => {
              // Filter out invalid sponsored pins (no image)
              const validSponsoredPins = enrichedSponsoredPins.filter(p => p.imageUrl);
              
              // Intersperse sponsored pins into regular feed (every 5th position)
              this.pins = this.intersperseSponsoredPins(regularPinsList, validSponsoredPins);
              console.log('Combined pins loaded:', this.pins.length);
              this.loading = false;
            },
            error: () => {
              this.pins = regularPinsList;
              this.loading = false;
            }
          });
        } else {
          this.pins = regularPinsList;
          console.log('Pins loaded:', this.pins.length);
          this.loading = false;
        }
      },
      error: (err) => {
        console.error('Error loading pins:', err);
        this.pins = [];
        this.loading = false;
      }
    });
  }

  /**
   * Intersperse sponsored pins into the regular feed
   * Places one sponsored pin approximately every 5 regular pins
   */
  private intersperseSponsoredPins(regularPins: Pin[], sponsoredPins: Pin[]): Pin[] {
    if (sponsoredPins.length === 0) return regularPins;
    if (regularPins.length === 0) return sponsoredPins;
    
    const result: Pin[] = [];
    let sponsoredIndex = 0;
    const insertInterval = 5; // Insert a sponsored pin every 5 regular pins
    
    for (let i = 0; i < regularPins.length; i++) {
      result.push(regularPins[i]);
      
      // Insert a sponsored pin after every 5 regular pins
      if ((i + 1) % insertInterval === 0 && sponsoredIndex < sponsoredPins.length) {
        result.push(sponsoredPins[sponsoredIndex]);
        sponsoredIndex++;
      }
    }
    
    // Add remaining sponsored pins at the end
    while (sponsoredIndex < sponsoredPins.length) {
      result.push(sponsoredPins[sponsoredIndex]);
      sponsoredIndex++;
    }
    
    return result;
  }
}