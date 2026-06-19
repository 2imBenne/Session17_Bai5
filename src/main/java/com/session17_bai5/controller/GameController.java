package com.session17_bai5.controller;

import com.session17_bai5.dto.CommentRequest;
import com.session17_bai5.dto.PurchaseRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GameController {

    @GetMapping("/games")
    public ResponseEntity<List<Map<String, Object>>> getAllGames() {
        List<Map<String, Object>> games = List.of(
                Map.of("id", 1, "name", "Space Invaders", "genre", "Arcade"),
                Map.of("id", 2, "name", "Pac-Man", "genre", "Maze"),
                Map.of("id", 3, "name", "Tetris", "genre", "Puzzle")
        );
        return ResponseEntity.ok(games);
    }

    @GetMapping("/games/{gameId}/play")
    public ResponseEntity<Map<String, Object>> playGame(@PathVariable Long gameId) {
        Map<String, Object> response = new HashMap<>();
        response.put("gameId", gameId);
        response.put("status", "PLAYING");
        response.put("message", "Game session started successfully");
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('PLAYER') and #playerId == authentication.name")
    @PostMapping("/games/purchase/{playerId}")
    public ResponseEntity<Map<String, Object>> purchaseItem(
            @PathVariable String playerId,
            @RequestBody PurchaseRequest purchaseRequest) {
        Map<String, Object> response = new HashMap<>();
        response.put("playerId", playerId);
        response.put("itemId", purchaseRequest.getItemId());
        response.put("quantity", purchaseRequest.getQuantity());
        response.put("status", "PURCHASED");
        response.put("message", "Item purchased successfully for player: " + playerId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated() and #comment.content.length() <= 500")
    @PostMapping("/games/comments")
    public ResponseEntity<Map<String, Object>> submitComment(
            @RequestBody CommentRequest comment) {
        Map<String, Object> response = new HashMap<>();
        response.put("gameId", comment.getGameId());
        response.put("content", comment.getContent());
        response.put("status", "SUBMITTED");
        response.put("message", "Comment submitted successfully");
        return ResponseEntity.ok(response);
    }

    @Secured({"ROLE_GAME_MODERATOR", "ROLE_ADMIN"})
    @DeleteMapping("/moderator/games/{gameId}")
    public ResponseEntity<Map<String, Object>> deleteGame(@PathVariable Long gameId) {
        Map<String, Object> response = new HashMap<>();
        response.put("gameId", gameId);
        response.put("status", "DELETED");
        response.put("message", "Game deleted successfully by moderator");
        return ResponseEntity.ok(response);
    }

    @Secured({"ROLE_GAME_MODERATOR", "ROLE_ADMIN"})
    @PutMapping("/moderator/games/{gameId}")
    public ResponseEntity<Map<String, Object>> updateGame(
            @PathVariable Long gameId,
            @RequestBody Map<String, Object> gameData) {
        Map<String, Object> response = new HashMap<>();
        response.put("gameId", gameId);
        response.put("updatedData", gameData);
        response.put("status", "UPDATED");
        response.put("message", "Game updated successfully by moderator");
        return ResponseEntity.ok(response);
    }

    @Secured({"ROLE_GAME_MODERATOR", "ROLE_ADMIN"})
    @DeleteMapping("/moderator/comments/{commentId}")
    public ResponseEntity<Map<String, Object>> moderateComment(@PathVariable Long commentId) {
        Map<String, Object> response = new HashMap<>();
        response.put("commentId", commentId);
        response.put("status", "REMOVED");
        response.put("message", "Comment removed by moderator");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/leaderboard/{gameId}")
    public ResponseEntity<List<Map<String, Object>>> getLeaderboard(@PathVariable Long gameId) {
        List<Map<String, Object>> leaderboard = List.of(
                Map.of("rank", 1, "playerName", "ProGamer99", "score", 99500),
                Map.of("rank", 2, "playerName", "ArcadeKing", "score", 88000),
                Map.of("rank", 3, "playerName", "PixelMaster", "score", 75200)
        );
        return ResponseEntity.ok(leaderboard);
    }
}
