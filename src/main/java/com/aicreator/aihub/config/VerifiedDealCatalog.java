package com.aicreator.aihub.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.aicreator.aihub.model.AiDeal;

/**
 * Curated catalog of 12 verified AI tool access guides with free-tier details, student offers,
 * official HTTPS source links, and standardized USD reference pricing.
 */
public final class VerifiedDealCatalog {

    public static final LocalDate VERIFIED_DATE = LocalDate.of(2026, 12, 8);

    private VerifiedDealCatalog() {
    }

    public static List<AiDeal> all() {
        return List.of(
                deal(
                        "CapCut", "Video", "/images/logos/capcut.png",
                        "FREE_FOREVER", false, false, null,
                        "Advanced AI effects, premium templates, and 4K/60fps exports require Pro or credits; exports using Pro assets trigger paywalls or watermarks depending on platform.",
                        "Create a free CapCut account on web, desktop, or mobile to edit timelines, cut clips, and export standard videos at no cost.",
                        "15.00",
                        "$19.99/month · $179.99/year (Pro; $15.00/month billed annually)",
                        "https://www.capcut.com/pricing"
                ),
                deal(
                        "Runway", "Video", "/images/logos/runway.png",
                        "FREE_CREDITS", false, true,
                        "25% off individual paid plans (Standard, Pro, Max) for verified college/university students and educators via SheerID; valid 1 year for students (excludes credit top-ups).",
                        "125 one-time credits (non-renewing), 5 GB storage, watermarked outputs, limited model selection, and no credit top-ups on Free.",
                        "Select Start Free on Runway to receive 125 one-time credits and test image-to-video generation before deciding whether to upgrade.",
                        "12.00",
                        "From $12/month (billed annually at $144/year) or $15/month (Standard)",
                        "https://runway.com/pricing"
                ),
                deal(
                        "Google Flow", "Video", "/images/logos/google-flow.png",
                        "FREE_CREDITS", false, true,
                        "Eligible university/college students in supported regions including Vietnam (18+) can claim 1 year free on Google One's student AI plan via SheerID; redeem by Dec 31, 2026; payment method required and auto-renews unless canceled.",
                        "50 daily credits for basic features without a subscription; requires a personal Google account (18+) in supported regions; free-tier videos in selected regions carry a watermark.",
                        "Sign in to Google Flow with an eligible Google account (18+) to start using 50 daily free credits, or verify student status via SheerID on Google One for the 1-year student offer.",
                        "4.99",
                        "From $4.99/month (Google AI Plus) · $19.99/month (Google AI Pro)",
                        "https://one.google.com/about/google-ai-plans/"
                ),
                deal(
                        "Pika", "Video", "/images/logos/pika.png",
                        "PAID_ONLY", false, false, null,
                        "Free account registration includes 0 monthly generation credits, so video generation requires purchasing credit packs or subscribing; Free outputs have no commercial license.",
                        "Create an account at Pika to explore the workspace interface, then review Starter plan pricing or standalone credit packs before generating clips.",
                        "8.00",
                        "From $8/month (billed annually at $96/year) or $10/month (Starter, 600 credits/month)",
                        "https://pika.art/pricing"
                ),
                deal(
                        "HeyGen", "Video", "/images/logos/heygen.png",
                        "FREE_FOREVER", false, false, null,
                        "Up to 3 watermarked videos per month, maximum 1 minute per video, 720p sharing links, stock avatars only, non-commercial use only.",
                        "Select Get Started Free on HeyGen to create up to 3 short avatar videos per month with stock avatars at no cost.",
                        "24.00",
                        "From $24/month (billed annually at $288/year) or $29/month (Creator)",
                        "https://www.heygen.com/pricing"
                ),
                deal(
                        "Suno", "Music", "/images/logos/suno.png",
                        "FREE_CREDITS", false, false, null,
                        "50 credits/day (resets daily without rollover), non-commercial personal use only, shared queue, and offline downloads restricted to paid plans.",
                        "Sign in to Suno to generate songs with 50 free credits renewed daily and share track links for personal, non-commercial practice.",
                        "8.00",
                        "From $8/month (billed annually at $96/year) or $10/month (Pro, 2,500 credits/month)",
                        "https://suno.com/pricing"
                ),
                deal(
                        "Moises", "Music", "/images/logos/moises.svg",
                        "FREE_FOREVER", false, false, null,
                        "Up to 5 uploads per calendar month, max 5 minutes per track, 2- or 4-stem separation only, MP3/M4A export (no WAV), smart tools limited to first minute, includes ads.",
                        "Create a free Moises account, upload an audio file you have permission to process, and separate vocals and backing tracks for practice.",
                        "3.33",
                        "From $3.33/month (billed annually at $39.99/year) or $5.99/month (Premium)",
                        "https://moises.ai/pricing/"
                ),
                deal(
                        "AIVA", "Music", "/images/logos/aiva.png",
                        "FREE_FOREVER", false, false, null,
                        "Up to 3 downloads per month in MP3 format only (no WAV or MIDI), non-commercial use only; AIVA retains copyright and requires credit attribution.",
                        "Register for AIVA's individual Free plan to compose instrumental tracks and download up to 3 MP3 files per month with attribution.",
                        "11.95",
                        "From $11.95/month (estimated regional equivalent, Standard billed annually) · $16.30/month monthly",
                        "https://www.aiva.ai/"
                ),
                deal(
                        "ElevenLabs", "Voice", "/images/logos/elevenlabs.svg",
                        "FREE_CREDITS", false, true,
                        "Eligible university students (18+ in supported regions) can verify status for 3 months free on Creator; institutional .edu emails can claim 1 year free of ElevenReader Ultra.",
                        "10,000 credits/month (~10 minutes of standard speech), non-rollover, no professional voice cloning, and no commercial license without attribution.",
                        "Choose the Free tier on ElevenLabs to access 10,000 monthly credits for Text-to-Speech and sound effects, or verify student eligibility with a school email.",
                        "5.00",
                        "From $5/month (billed annually) or $6/month (Starter, 30,000 credits/month)",
                        "https://elevenlabs.io/pricing"
                ),
                deal(
                        "Vbee AIVoice", "Voice", "/images/logos/vbee.svg",
                        "FREE_CREDITS", false, false, null,
                        "3,000 free characters per day, restricted to 1 device, limited audio previews, and extra character packs cannot be purchased on the Free tier.",
                        "Register a free account on Vbee to convert short texts using 20+ standard voices within the daily 3,000-character allowance.",
                        "1.10",
                        "From $1.10/month (estimated regional equivalent, Standard billed annually at $13.19/year) · $5.80/month monthly",
                        "https://vbee.vn/vi/pricing"
                ),
                deal(
                        "Adobe Firefly", "Video", "/images/logos/adobe-firefly.svg",
                        "FREE_CREDITS", true, true,
                        "Eligible students and teachers receive discounted first-year pricing on Adobe Creative Cloud All Apps ($15.99–$19.99/month typical first-year student promo), including built-in Firefly generative credits.",
                        "Firefly Free provides limited generative credits on select models; the 7-day Creative Cloud free trial requires a payment method and converts to paid unless canceled.",
                        "Sign in with a free Adobe account to use Firefly's free generative credits on the web, or start Adobe's official 7-day Creative Cloud free trial (and check Student & Teacher pricing).",
                        "9.99",
                        "From $9.99/month (Firefly Standard) · $19.99/month (Pro)",
                        "https://www.adobe.com/products/firefly.html"
                ),
                deal(
                        "Descript", "Video", "/images/logos/descript.svg",
                        "FREE_FOREVER", false, true,
                        "Verified students, educators, and eligible nonprofits qualify for the EDU/NFP plan at $8/month (billed annually) or $12/month monthly (up to 3 seats per Drive).",
                        "1 media/transcription hour per month, 100 one-time AI credits, and 720p video exports with a Descript watermark.",
                        "Create a free Descript account to test text-based video and audio editing each month, or apply with an institutional email through Descript's Education & Nonprofit program.",
                        "16.00",
                        "From $16/month (billed annually) or $24/month (Hobbyist) · Student EDU $8/month (billed annually)",
                        "https://www.descript.com/pricing"
                )
        );
    }

    private static AiDeal deal(String name, String category, String logoUrl, String freeAccessType,
                               boolean hasFreeTrial, boolean hasStudentOffer, String studentOfferDetails,
                               String freeLimitations, String freeMethod, String monthlyUsd,
                               String optionalPaidPrice, String dealLink) {
        AiDeal deal = new AiDeal();
        deal.setToolName(name);
        deal.setCategory(category);
        deal.setLogoUrl(logoUrl);
        deal.setFreeAccessType(freeAccessType);
        deal.setHasFreeTrial(hasFreeTrial);
        deal.setHasStudentOffer(hasStudentOffer);
        deal.setStudentOfferDetails(studentOfferDetails);
        deal.setFreeLimitations(freeLimitations);
        deal.setFreeMethod(freeMethod);
        deal.setCheapestPrice(monthlyUsd == null ? null : new BigDecimal(monthlyUsd));
        deal.setOptionalPaidPrice(optionalPaidPrice);
        deal.setDealLink(dealLink);
        deal.setLastVerifiedDate(VERIFIED_DATE);
        return deal;
    }
}
