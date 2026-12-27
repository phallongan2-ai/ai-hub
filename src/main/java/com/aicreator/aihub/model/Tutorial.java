package com.aicreator.aihub.model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.ToolLogoRegistry;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * JPA entity representing an AI combination tutorial in the {@code tutorials} table.
 * Stores workflow steps, copyable prompts, validated video/thumbnail/audio media references,
 * featured pinning metadata, and tool lists resolved via {@link ToolLogoRegistry}.
 */
@Entity
@Table(name = "tutorials")
public class Tutorial {

    public static final List<String> CATEGORIES = List.of("Video AI", "Music AI", "Music AI / Video AI");
    public static final List<String> DIFFICULTIES = List.of("Beginner", "Intermediate", "Advanced");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Enter a title.")
    @Size(max = 200, message = "Use at most 200 characters for the title.")
    @Column(nullable = false, length = 200)
    private String title;

    @NotBlank(message = "Select a category.")
    @Pattern(regexp = "Video AI|Music AI|Music AI / Video AI", message = "Invalid tutorial category.")
    @Column(nullable = false, length = 32)
    private String category;

    @Size(max = 600, message = "Use at most 600 characters for the description.")
    @Column(length = 600)
    private String description;

    @Pattern(regexp = "|Beginner|Intermediate|Advanced", message = "Invalid difficulty level.")
    @Column(length = 24)
    private String difficulty;

    @Size(max = 24, message = "Use at most 24 characters for the duration.")
    @Column(length = 24)
    private String duration;

    @Size(max = 512, message = "Use at most 512 characters for the thumbnail URL.")
    @Column(name = "thumbnail_url", length = 512)
    private String thumbnailUrl;

    @NotBlank(message = "Enter a video URL or local video path.")
    @Size(max = 512, message = "Use at most 512 characters for the URL.")
    @Column(name = "video_embed_url", nullable = false, length = 512)
    private String videoEmbedUrl;

    @NotBlank(message = "Enter the tools used.")
    @Size(max = 500, message = "Use at most 500 characters for the list of tools.")
    @Column(name = "tools_used", nullable = false, length = 500)
    private String toolsUsed;

    @NotBlank(message = "Enter a prompt.")
    @Size(max = 16000, message = "Use at most 16,000 characters for the prompt.")
    @Column(name = "prompt_text", nullable = false, columnDefinition = "TEXT")
    private String promptText;

    @NotBlank(message = "Enter the tutorial steps.")
    @Size(max = 16000, message = "Use at most 16,000 characters for the guide.")
    @Column(name = "steps_content", nullable = false, columnDefinition = "TEXT")
    private String stepsContent;

    @Column(name = "featured")
    private Boolean featured = Boolean.FALSE;

    @Min(value = 1, message = "Pin order must be 1 or greater.")
    @Column(name = "pin_order")
    private Integer pinOrder;

    @Column(name = "pinned_at")
    private LocalDateTime pinnedAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Size(max = 64, message = "Use at most 64 characters for the estimated completion time.")
    @Column(name = "estimated_time", length = 64)
    private String estimatedTime;

    @Size(max = 512, message = "Use at most 512 characters for the audio preview URL.")
    @Column(name = "audio_preview_url", length = 512)
    private String audioPreviewUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void assignCreationDate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (featured == null) {
            featured = Boolean.FALSE;
        }
        if (Boolean.TRUE.equals(featured) && pinnedAt == null) {
            pinnedAt = createdAt;
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null || description.isBlank() ? null : description.strip();
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty == null || difficulty.isBlank() ? null : difficulty.strip();
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration == null || duration.isBlank() ? null : duration.strip();
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl == null || thumbnailUrl.isBlank() ? null : thumbnailUrl.strip();
    }

    public String getVideoEmbedUrl() {
        return videoEmbedUrl;
    }

    public void setVideoEmbedUrl(String videoEmbedUrl) {
        this.videoEmbedUrl = videoEmbedUrl;
    }

    public String getToolsUsed() {
        return toolsUsed;
    }

    public void setToolsUsed(String toolsUsed) {
        this.toolsUsed = toolsUsed;
    }

    public String getPromptText() {
        return promptText;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public String getStepsContent() {
        return stepsContent;
    }

    public void setStepsContent(String stepsContent) {
        this.stepsContent = stepsContent;
    }

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = Boolean.TRUE.equals(featured);
    }

    public boolean isFeaturedTutorial() {
        return Boolean.TRUE.equals(featured);
    }

    public LocalDateTime getPinnedAt() {
        return pinnedAt;
    }

    public void setPinnedAt(LocalDateTime pinnedAt) {
        this.pinnedAt = pinnedAt;
    }

    public Integer getPinOrder() {
        return pinOrder;
    }

    public void setPinOrder(Integer pinOrder) {
        this.pinOrder = pinOrder;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(String estimatedTime) {
        this.estimatedTime = estimatedTime == null || estimatedTime.isBlank() ? null : estimatedTime.strip();
    }

    public String getAudioPreviewUrl() {
        return audioPreviewUrl;
    }

    public void setAudioPreviewUrl(String audioPreviewUrl) {
        this.audioPreviewUrl = audioPreviewUrl == null || audioPreviewUrl.isBlank() ? null : audioPreviewUrl.strip();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Transient
    public boolean isNewRelease() {
        if (publishedAt == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        return !now.isBefore(publishedAt) && !now.isAfter(publishedAt.plusDays(14));
    }

    @Transient
    public String getSafeAudioPreviewUrl() {
        return MediaLinks.localAudio(audioPreviewUrl);
    }

    @Transient
    public String getSafeThumbnailUrl() {
        return MediaLinks.thumbnail(thumbnailUrl);
    }

    @Transient
    public String getSafeLocalVideoUrl() {
        return MediaLinks.localVideo(videoEmbedUrl);
    }

    @Transient
    public String getSafeEmbedUrl() {
        return MediaLinks.embed(videoEmbedUrl);
    }

    @Transient
    public String getSafeWatchUrl() {
        return MediaLinks.watch(videoEmbedUrl);
    }

    @Transient
    public List<String> getToolList() {
        if (toolsUsed == null || toolsUsed.isBlank()) {
            return List.of();
        }
        return Arrays.stream(toolsUsed.split(","))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    @Transient
    public List<ToolLogoRegistry.ToolBadge> getToolBadges() {
        return ToolLogoRegistry.resolveList(toolsUsed);
    }
}
