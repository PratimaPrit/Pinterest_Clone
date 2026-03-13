package com.pinterest.collaboration.entity;

/**
 * Enum representing the role of a collaborator on a board.
 */
public enum CollaboratorRole {
    OWNER,      // Full control, can delete board
    EDITOR,     // Can add/edit/delete pins
    VIEWER      // Read-only access
}
