package com.aicreator.aihub;

import java.math.BigDecimal;
import java.util.Set;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EntityValidationTests {

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void tutorialConstraintsEnforceCategoryDifficultyPinOrderAndRequiredFields() {
        Tutorial valid = new Tutorial();
        valid.setTitle("Valid AI Guide");
        valid.setCategory("Music AI / Video AI");
        valid.setDifficulty("Beginner");
        valid.setVideoEmbedUrl("https://www.youtube.com/embed/Vfai49qhluA");
        valid.setToolsUsed("ChatGPT, Suno");
        valid.setPromptText("Write lyrics");
        valid.setStepsContent("Step 1");
        valid.setPinOrder(1);
        assertThat(validator.validate(valid)).isEmpty();

        Tutorial invalid = new Tutorial();
        invalid.setTitle(" ");
        invalid.setCategory("Audio AI");
        invalid.setDifficulty("Expert");
        invalid.setPinOrder(0);
        invalid.setVideoEmbedUrl("");
        invalid.setToolsUsed("");
        invalid.setPromptText("");
        invalid.setStepsContent("");
        Set<ConstraintViolation<Tutorial>> violations = validator.validate(invalid);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("title", "category", "difficulty", "pinOrder",
                        "videoEmbedUrl", "toolsUsed", "promptText", "stepsContent");
    }

    @Test
    void aiDealConstraintsEnforceUsdPrecisionCategoryAndAccessType() {
        AiDeal valid = new AiDeal();
        valid.setToolName("Suno");
        valid.setCategory("Music");
        valid.setFreeAccessType("FREE_CREDITS");
        valid.setFreeMethod("50 daily credits");
        valid.setCheapestPrice(new BigDecimal("8.00"));
        valid.setDealLink("https://suno.com/pricing");
        assertThat(validator.validate(valid)).isEmpty();

        AiDeal invalidScale = new AiDeal();
        invalidScale.setToolName("Suno");
        invalidScale.setCategory("Music");
        invalidScale.setFreeAccessType("INVALID_TYPE");
        invalidScale.setFreeMethod("50 credits");
        invalidScale.setCheapestPrice(new BigDecimal("8.999"));
        invalidScale.setDealLink("https://suno.com/pricing");
        assertThat(validator.validate(invalidScale))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("freeAccessType", "cheapestPrice");

        AiDeal negativePrice = new AiDeal();
        negativePrice.setToolName("Tool");
        negativePrice.setCategory("InvalidCat");
        negativePrice.setFreeMethod("Guide");
        negativePrice.setCheapestPrice(new BigDecimal("-0.01"));
        negativePrice.setDealLink("https://example.org");
        assertThat(validator.validate(negativePrice))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("category", "cheapestPrice");
    }
}
