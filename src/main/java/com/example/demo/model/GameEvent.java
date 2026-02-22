package com.example.demo.model;

public class GameEvent {
    private String playerId;
    private String eventType; // e.g., "LEVEL_UP", "PURCHASE"
    private int score;
	public GameEvent(String playerId, String eventType, int score) {
		super();
		this.playerId = playerId;
		this.eventType = eventType;
		this.score = score;
	}
	public String getPlayerId() {
		return playerId;
	}
	public void setPlayerId(String playerId) {
		this.playerId = playerId;
	}
	public String getEventType() {
		return eventType;
	}
	public void setEventType(String eventType) {
		this.eventType = eventType;
	}
	public int getScore() {
		return score;
	}
	public void setScore(int score) {
		this.score = score;
	}
    
    
}