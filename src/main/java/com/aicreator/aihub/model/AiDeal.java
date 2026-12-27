package com.aicreator.aihub.model;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.ToolLogoRegistry;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * JPA entity representing a curated AI tool access guide in the {@code ai_deals} table.
 * Prioritizes legitimate free tiers ({@code FREE_FOREVER}, {@code FREE_CREDITS}, {@code FREE_TRIAL})
 * and verified student offers while keeping optional paid subscription upgrades separated in USD.
 */
@Entity
@Table(name = "ai_deals")
public class AiDeal {

    public static final List<String> CATEGORIES = List.of("Video", "Music", "Voice");

    public static final Map<String, String> CATEGORY_LABELS;
    public static final Map<String, String> FREE_ACCESS_LABELS;
    public static final Map<String, String> PRICING_FILTERS;

    static {
        Map<String, String> categories = new LinkedHashMap<>();
        categories.put("Video", "Video AI");
        categories.put("Music", "Music AI");
        categories.put("Voice", "Voice AI");
        CATEGORY_LABELS = Collections.unmodifiableMap(categories);

        Map<String, String> accessTypes = new LinkedHashMap<>();
        accessTypes.put("FREE_FOREVER", "Free Forever");
        accessTypes.put("FREE_CREDITS", "Free Credits");
        accessTypes.put("FREE_TRIAL", "Free Trial");
        accessTypes.put("PAID_ONLY", "Paid Only");
        FREE_ACCESS_LABELS = Collections.unmodifiableMap(accessTypes);

        Map<String, String> filters = new LinkedHashMap<>();
        filters.put("", "All Tools");
        filters.put("free-forever", "Free Forever");
        filters.put("free-credits", "Free Credits");
        filters.put("free-trial", "Free Trial");
        filters.put("student-offers", "Student Offers");
        filters.put("cheapest-plans", "Cheapest Plans");
        PRICING_FILTERS = Collections.unmodifiableMap(filters);
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Enter a tool name.")
    @Size(max = 120, message = "Use at most 120 characters for the tool name.")
    @Column(name = "tool_name", nullable = false, length = 120)
    private String toolName;

    @NotBlank(message = "Select a category.")
    @Pattern(regexp = "Video|Music|Voice", message = "Invalid tool category.")
    @Column(nullable = false, length = 12)
    private String category;

    @Size(max = 512, message = "Use at most 512 characters for the logo path or URL.")
    @Column(name = "logo_url", length = 512)
    private String logoUrl;

    @Pattern(regexp = "FREE_FOREVER|FREE_CREDITS|FREE_TRIAL|PAID_ONLY", message = "Select a valid free access type.")
    @Column(name = "free_access_type", length = 24)
    private String freeAccessType = "FREE_FOREVER";

    @Column(name = "has_free_trial")
    private Boolean hasFreeTrial = Boolean.FALSE;

    @Column(name = "has_student_offer")
    private Boolean hasStudentOffer = Boolean.FALSE;

    @Size(max = 500, message = "Use at most 500 characters for student offer details.")
    @Column(name = "student_offer_details", length = 500)
    private String studentOfferDetails;

    @Size(max = 4000, message = "Use at most 4,000 characters for free plan limitations.")
    @Column(name = "free_limitations", columnDefinition = "TEXT")
    private String freeLimitations;

    @NotBlank(message = "Enter instructions for checking or claiming the free plan.")
    @Size(max = 16000, message = "Use at most 16,000 characters for the guide.")
    @Column(name = "free_method", nullable = false, columnDefinition = "TEXT")
    private String freeMethod;

    @DecimalMin(value = "0.00", message = "The price must be zero or greater.")
    @Digits(integer = 13, fraction = 2, message = "Enter a valid USD amount with up to 2 decimal places (for example, 9.99).")
    @Column(name = "cheapest_price", precision = 15, scale = 2)
    private BigDecimal cheapestPrice;

    @Size(max = 255, message = "Use at most 255 characters for optional paid upgrade details.")
    @Column(name = "optional_paid_price", length = 255)
    private String optionalPaidPrice;

    @NotBlank(message = "Enter an official website link.")
    @Size(max = 1024, message = "Use at most 1,024 characters for the link.")
    @Column(name = "deal_link", nullable = false, length = 1024)
    private String dealLink;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "last_verified_date")
    private LocalDate lastVerifiedDate;

    @Transient
    public String getSafeDealLink() {
        return MediaLinks.external(dealLink);
    }

    @Transient
    public String getSafeLogoUrl() {
        return MediaLinks.logo(logoUrl);
    }

    @Transient
    public ToolLogoRegistry.ToolBadge getToolBadge() {
        return ToolLogoRegistry.resolve(toolName, logoUrl);
    }

    @Transient
    public String getCategoryLabel() {
        if (category == null) {
            return "";
        }
        return CATEGORY_LABELS.getOrDefault(category, category);
    }

    @Transient
    public String getEffectiveFreeAccessType() {
        return (freeAccessType == null || freeAccessType.isBlank()) ? "FREE_FOREVER" : freeAccessType;
    }

    @Transient
    public boolean hasFreeAccess() {
        return !"PAID_ONLY".equals(getEffectiveFreeAccessType());
    }

    @Transient
    public String getFreeAccessBadgeLabel() {
        return FREE_ACCESS_LABELS.getOrDefault(getEffectiveFreeAccessType(), "Free Access");
    }

    @Transient
    public String getFreeAccessBadgeClass() {
        return switch (getEffectiveFreeAccessType()) {
            case "FREE_FOREVER", "FREE_CREDITS" -> "badge-free";
            case "FREE_TRIAL" -> "badge-trial";
            default -> "badge-paid";
        };
    }

    @Transient
    public boolean isFreeTrialAvailable() {
        return Boolean.TRUE.equals(hasFreeTrial) || "FREE_TRIAL".equals(getEffectiveFreeAccessType());
    }

    @Transient
    public boolean isStudentOfferAvailable() {
        return Boolean.TRUE.equals(hasStudentOffer);
    }

    @Transient
    public String getStartingPriceDisplay() {
        if (hasFreeAccess()) {
            return "Free · $0.00";
        }
        if (optionalPaidPrice != null && !optionalPaidPrice.isBlank()) {
            return optionalPaidPrice;
        }
        if (cheapestPrice != null && cheapestPrice.signum() > 0) {
            return "From " + formatUsd(cheapestPrice) + "/month";
        }
        return "Check official pricing";
    }

    @Transient
    public String getOptionalPaidDisplay() {
        if (optionalPaidPrice != null && !optionalPaidPrice.isBlank()) {
            return optionalPaidPrice;
        }
        if (cheapestPrice != null && cheapestPrice.signum() > 0) {
            return "From " + formatUsd(cheapestPrice) + "/month";
        }
        return "Check official pricing";
    }

    @Transient
    public String getFormattedUsdPrice() {
        if (cheapestPrice == null) {
            return "Check official pricing";
        }
        if (cheapestPrice.signum() == 0) {
            return "Free · $0.00";
        }
        return formatUsd(cheapestPrice);
    }

    public static String formatUsd(BigDecimal amount) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat format = new DecimalFormat("$#,##0.00", symbols);
        return format.format(amount);
    }

    public Long getId() {
        return id;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName == null ? null : toolName.strip();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getFreeAccessType() {
        return freeAccessType;
    }

    public void setFreeAccessType(String freeAccessType) {
        this.freeAccessType = (freeAccessType == null || freeAccessType.isBlank()) ? "FREE_FOREVER" : freeAccessType.strip();
    }

    public Boolean getHasFreeTrial() {
        return hasFreeTrial;
    }

    public void setHasFreeTrial(Boolean hasFreeTrial) {
        this.hasFreeTrial = Boolean.TRUE.equals(hasFreeTrial);
    }

    public Boolean getHasStudentOffer() {
        return hasStudentOffer;
    }

    public void setHasStudentOffer(Boolean hasStudentOffer) {
        this.hasStudentOffer = Boolean.TRUE.equals(hasStudentOffer);
    }

    public String getStudentOfferDetails() {
        return studentOfferDetails;
    }

    public void setStudentOfferDetails(String studentOfferDetails) {
        this.studentOfferDetails = studentOfferDetails == null || studentOfferDetails.isBlank()
                ? null : studentOfferDetails.strip();
    }

    public String getFreeLimitations() {
        return freeLimitations;
    }

    public void setFreeLimitations(String freeLimitations) {
        this.freeLimitations = freeLimitations == null || freeLimitations.isBlank()
                ? null : freeLimitations.strip();
    }

    public String getFreeMethod() {
        return freeMethod;
    }

    public void setFreeMethod(String freeMethod) {
        this.freeMethod = freeMethod;
    }

    public BigDecimal getCheapestPrice() {
        return cheapestPrice;
    }

    public void setCheapestPrice(BigDecimal cheapestPrice) {
        this.cheapestPrice = cheapestPrice;
    }

    public String getOptionalPaidPrice() {
        return optionalPaidPrice;
    }

    public void setOptionalPaidPrice(String optionalPaidPrice) {
        this.optionalPaidPrice = optionalPaidPrice == null || optionalPaidPrice.isBlank()
                ? null : optionalPaidPrice.strip();
    }

    public String getDealLink() {
        return dealLink;
    }

    public void setDealLink(String dealLink) {
        this.dealLink = dealLink == null ? null : dealLink.strip();
    }

    public LocalDate getLastVerifiedDate() {
        return lastVerifiedDate;
    }

    public void setLastVerifiedDate(LocalDate lastVerifiedDate) {
        this.lastVerifiedDate = lastVerifiedDate;
    }
}
