package com.aicreator.aihub;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.config.ShopContactConfig;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.UserRepository;
import com.aicreator.aihub.service.AiDealService;
import com.aicreator.aihub.service.FavoriteTutorialService;
import com.aicreator.aihub.service.TutorialService;
import com.aicreator.aihub.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import(SecurityConfig.class)
class ShopContactTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void shopContactConfigValidatesHttpsLinksAndQrPathSafely() {
        ShopContactConfig valid = ShopContactConfig.of(
                "AI TOOLIFY", "AI TOOLIFY SHOP", "@AITOOLIFY_BOT",
                "https://t.me/AITOOLIFY_BOT", "/images/contact/aitoolify-telegram-qr.png");
        assertThat(valid.name()).isEqualTo("AI TOOLIFY");
        assertThat(valid.label()).isEqualTo("AI TOOLIFY SHOP");
        assertThat(valid.telegramUsername()).isEqualTo("@AITOOLIFY_BOT");
        assertThat(valid.safeTelegramUrl()).isEqualTo("https://t.me/AITOOLIFY_BOT");
        assertThat(valid.qrImagePath()).isEqualTo("/images/contact/aitoolify-telegram-qr.png");
        assertThat(valid.qrImageAvailable()).isTrue();

        ShopContactConfig unsafe = ShopContactConfig.of(
                " ", " ", " ", "javascript:alert(1)", "/images/contact/../secret.png");
        assertThat(unsafe.name()).isEqualTo("AI TOOLIFY");
        assertThat(unsafe.safeTelegramUrl()).isNull();
        assertThat(unsafe.qrImagePath()).isNull();
        assertThat(unsafe.qrImageAvailable()).isFalse();
    }

    @Test
    void navigationIncludesContactShopAnchorOnPublicPagesWithoutAuthentication() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/deals#contact-shop\"")))
                .andExpect(content().string(containsString(">Contact Shop</a>")));

        mvc.perform(get("/tutorials"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/deals#contact-shop\"")));
    }

    @Test
    void dealsPageRendersContactShopSectionAndTelegramQrModalWithoutAuthentication() throws Exception {
        mvc.perform(get("/deals"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("shopContact"))
                .andExpect(content().string(containsString("id=\"contact-shop\"")))
                .andExpect(content().string(containsString("AI TOOLIFY SHOP")))
                .andExpect(content().string(containsString("Looking for Affordable AI Subscriptions")))
                .andExpect(content().string(containsString("https://t.me/AITOOLIFY_BOT")))
                .andExpect(content().string(containsString("@AITOOLIFY_BOT")))
                .andExpect(content().string(containsString("Contact via Telegram")))
                .andExpect(content().string(containsString("Scan QR Code")))
                .andExpect(content().string(containsString("id=\"telegram-qr-modal\"")))
                .andExpect(content().string(containsString("/images/contact/aitoolify-telegram-qr.png")))
                .andExpect(content().string(not(containsString("Original Telegram QR image unavailable"))))
                .andExpect(content().string(containsString("Scan this QR code using Telegram to contact our shop.")))
                .andExpect(content().string(containsString("Copy Username")));
    }
}
