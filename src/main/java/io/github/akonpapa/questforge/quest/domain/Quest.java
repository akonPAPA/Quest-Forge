package io.github.akonpapa.questforge.quest.domain;

import java.time.Instant;
import java.util.UUID;

public final class Quest {

    private static final int MAX_TITLE_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 2_000;
    private static final int MAX_PARTICIPANT_LIMIT = 10_000;

    private final UUID id;
    private final String title;
    private final String description;
    private final int maxParticipants;
    private final Instant deadlineAt;

    private int currentParticipants;
    private QuestStatus status;

    private Quest(
            UUID id,
            String title,
            String description,
            int maxParticipants,
            Instant deadlineAt
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.maxParticipants = maxParticipants;
        this.deadlineAt = deadlineAt;
        this.currentParticipants = 0;
        this.status = QuestStatus.DRAFT;
    }

    public static Quest create(
            UUID id,
            String title,
            String description,
            int maxParticipants,
            Instant deadlineAt,
            Instant now
    ) {
        if(id==null){
            throw new IllegalArgumentException("Quest ID cannot be null");
        }
        title = title.trim();
        if(title==null || title.isEmpty()){
            throw new IllegalArgumentException("Quest title cannot be null or empty");
        }
        if(title.length() > MAX_TITLE_LENGTH){
            throw new IllegalArgumentException("Quest title is more than " + MAX_TITLE_LENGTH + " characters pls reduce it");
        }
        if(description==null || description.trim().isEmpty()){
            throw new IllegalArgumentException("Quest description cannot be null or empty");
        }
        if(description.length() > MAX_DESCRIPTION_LENGTH){
            throw new IllegalArgumentException("Quest description is more than " + MAX_DESCRIPTION_LENGTH + " characters pls reduce it");
        }
        if(maxParticipants <= 0 || maxParticipants > MAX_PARTICIPANT_LIMIT){
            throw new IllegalArgumentException("Invalid participant limit");
        }
        if(deadlineAt == null){
            throw new IllegalArgumentException("Quest deadline cannot be null");
        }
        if(now == null){
            throw new IllegalArgumentException("Current time cannot be null");
        }
        if(deadlineAt.isBefore(now)){
            throw new IllegalArgumentException("Quest deadline cannot be in the past");
        }

        return new Quest(id, title, description, maxParticipants, deadlineAt);
    }

    public void publish(Instant now) {
        // TODO
    }

    public void activate(Instant now) {
        // TODO
    }

    public void reserveParticipantSlot(Instant now) {
        // TODO
    }

    public void complete() {
        // TODO
    }

    public void expire(Instant now) {
        // TODO
    }

    public void cancel() {
        // TODO
    }

    public boolean hasAvailableCapacity() {
        // TODO
        return false;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public int getCurrentParticipants() {
        return currentParticipants;
    }

    public Instant getDeadlineAt() {
        return deadlineAt;
    }

    public QuestStatus getStatus() {
        return status;
    }
}