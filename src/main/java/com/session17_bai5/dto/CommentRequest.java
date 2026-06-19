package com.session17_bai5.dto;

public class CommentRequest {

    private Long gameId;
    private String content;

    public CommentRequest() {
    }

    public CommentRequest(Long gameId, String content) {
        this.gameId = gameId;
        this.content = content;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
