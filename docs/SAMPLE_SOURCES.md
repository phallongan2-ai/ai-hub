# AI Hub sample sources

**Sources updated December 8, 2026.** The five exercises and prompts were written for this project. The twelve tool guides below use verified official USD pricing where published; where a provider bills primarily in EUR or regional currency (AIVA in EUR; Vbee AIVoice in VND), amounts are converted to USD using ECB (`1 EUR = 1.0865 USD`, Dec 7, 2026) and State Bank of Vietnam (`25,695 VND/USD`, early Dec 2026) reference rates and explicitly labeled as estimated regional equivalents. Users operate each service themselves; AI Hub never creates accounts or makes purchases for visitors.

## Tool guides

| Tool | Free access / student offer (verified Dec 8, 2026) | Optional paid upgrade (USD) | Official sources |
| --- | --- | --- | --- |
| CapCut · Video AI | **Free Forever:** basic timeline editing and standard exports on web/desktop/mobile; advanced AI effects and 4K/60fps require Pro or credits. | $19.99/month · $179.99/year (Pro; $15.00/month billed annually) | [CapCut Pricing](https://www.capcut.com/pricing) |
| Runway · Video AI | **Free Credits:** 125 one-time credits (non-renewing), 5 GB storage, watermarked outputs. **Student Offer:** 25% off paid plans via SheerID (1-year student verification, excludes top-ups). | From $12/month (billed annually at $144/year) or $15/month (Standard) | [Runway Pricing](https://runwayml.com/pricing) · [Runway Educators](https://runwayml.com/educators) |
| Google Flow · Video AI | **Free Credits:** 50 daily credits for 18+ Google accounts in supported regions (free-tier videos in selected regions carry a watermark). **Student Offer:** Eligible students in supported regions including Vietnam (18+) can claim 1 year free on Google One's student AI plan via SheerID; redeem by Dec 31, 2026; auto-renews unless canceled. | From $4.99/month (Google AI Plus) · $19.99/month (Google AI Pro) | [Google AI Plans](https://one.google.com/about/google-ai-plans/) · [Flow Eligibility](https://support.google.com/flow/answer/16353333?hl=en) |
| Pika · Video AI | **Paid Only** for generation: Free account includes 0 monthly credits; generation requires credit packs or a paid plan (Free excludes commercial license). | From $8/month (billed annually at $96/year) or $10/month (Starter, 600 credits/month) | [Pika Pricing](https://pika.art/pricing) |
| HeyGen · Video AI | **Free Forever:** up to 3 watermarked videos/month, max 1 minute each, 720p sharing links, stock avatars, non-commercial use. | From $24/month (billed annually at $288/year) or $29/month (Creator) | [HeyGen Pricing](https://www.heygen.com/pricing) |
| Suno · Music AI | **Free Credits:** 50 credits/day (resets daily without rollover), non-commercial personal use; offline downloads restricted to paid plans. | From $8/month (billed annually at $96/year) or $10/month (Pro, 2,500 credits/month) | [Suno Pricing](https://suno.com/pricing) |
| Moises · Music AI | **Free Forever:** up to 5 uploads/month (max 5 minutes each), 2- or 4-stem separation, MP3/M4A export, ads, smart tools limited to first minute. | From $3.33/month (billed annually at $39.99/year) or $5.99/month (Premium) | [Moises Pricing](https://moises.ai/pricing/) |
| AIVA · Music AI | **Free Forever:** up to 3 MP3 downloads/month (no WAV/MIDI), non-commercial only with required AIVA attribution. | From $11.95/month (estimated regional equivalent, Standard billed annually) · $16.30/month monthly | [AIVA](https://www.aiva.ai/) |
| ElevenLabs · Voice AI | **Free Credits:** 10,000 credits/month (~10 mins speech), non-rollover, non-commercial without attribution. **Student Offer:** 3 months free Creator (supported regions, 18+); 1 year free ElevenReader Ultra with `.edu` email. | From $5/month (billed annually) or $6/month (Starter, 30,000 credits/month) | [ElevenLabs Pricing](https://elevenlabs.io/pricing) |
| Vbee AIVoice · Voice AI | **Free Credits:** 3,000 characters/day on 1 device, 20+ standard voices; extra character packs unavailable on Free. | From $1.10/month (estimated regional equivalent, Standard billed annually at $13.19/year) · $5.80/month monthly | [Vbee Pricing](https://vbee.vn/vi/pricing) |
| Adobe Firefly · Video AI | **Free Credits + Free Trial + Student Offer:** Firefly Free includes limited generative credits; Creative Cloud All Apps offers a 7-day free trial (cancels before billing) and discounted first-year Student & Teacher pricing ($15.99–$19.99/month typical promo) with built-in Firefly credits. | From $9.99/month (Firefly Standard) · $19.99/month (Pro) | [Adobe Firefly](https://www.adobe.com/products/firefly.html) |
| Descript · Video AI | **Free Forever:** 1 media hour/month + 100 one-time AI credits, 720p watermarked export. **Student Offer:** Verified students, educators & nonprofits qualify for EDU/NFP at $8/month (billed annually) or $12/month (monthly), up to 3 seats. | From $16/month (billed annually) or $24/month (Hobbyist) · Student EDU $8/month (billed annually) | [Descript Pricing](https://www.descript.com/pricing) |

Compare prices only within the stated product, billing period, and store. Regional eligibility may appear only after sign-in. When editing a guide, verify the plan name, market, platform, billing period, and amount. Leave the price blank if you cannot verify it.

## Videos for the five exercises

Each video demonstrates one tool or step. On December 4, 2026, YouTube oEmbed returned HTTP 200 for all five URLs. Checks covered the channel, title, and iframe video ID. Playback depends on network access, region, and the owner’s embed settings.

| Exercise | Demonstrated technique | Channel and link |
| --- | --- | --- |
| Make a music video from a chorus | Import footage and audio and arrange them on the CapCut Desktop timeline. | [CapCut · A Beginner’s Guide to CapCut’s Desktop App](https://www.youtube.com/watch?v=bUXcEHiaJ6M) |
| Animate a café photograph | Direct motion from a reference image. | [Runway · Gen-4 Image to Video](https://www.youtube.com/watch?v=OLWd5O1O66s) |
| Tell a three-shot story with Google Flow | Start a project and prompt shots in Flow. | [Google · Creating in Flow](https://www.youtube.com/watch?v=9nVEfjmDlVk) |
| Compose a duet for Vietnamese zither and bamboo flute | Use simple and custom generation modes in Suno. | [Suno Music · How to Use Suno](https://www.youtube.com/watch?v=Vfai49qhluA) |
| Isolate a backing track to practice singing in time | Separate tracks to practice with the beat. | [Moises · How to Use the Moises App to Practice Any Song](https://www.youtube.com/watch?v=nxri8JwkJtk) |

## Load sample data

`SampleDataInitializer` runs only when `aihub.seed-samples=true`. Append `--aihub.seed-samples=true` after the JAR name for one launch, then use the normal command. If using `AIHUB_SEED_SAMPLES`, clear it from the PowerShell session afterward.

Each group loads only when its table is empty. Both groups share a transaction and a MySQL lock held through commit. Concurrent starts cannot insert duplicates. Normally, deletions survive restart. Explicitly reseeding an empty table restores its samples.

## Images and UI libraries

The three ImageGen WebP illustrations in `src/main/resources/static/images/` are packaged in the JAR. Provider videos load separately when a visitor presses play.

| File | Image generation prompt |
| --- | --- |
| `studio.webp` | Horizontal 3:2 composition with a dark blue and orange cassette recorder, steel headphones with cream pads, and a loose cassette. Red-orange background, studio lighting, long shadows, no text or logos. |
| `camera.webp` | Vintage silver and charcoal 35 mm movie camera, glass lens, and black reel. Angled view, pale purple background, subtle grain, no text or logos. |
| `keys.webp` | Small ivory and dark blue analog synthesizer, black and white keys, coiled cable, pale yellow background. Overhead view, distinct shadows, no text or logos. |

Bootstrap 5.3.8 uses the MIT license in `static/vendor/bootstrap-LICENSE.txt`. DM Sans uses the SIL Open Font License in `static/fonts/OFL.txt`.

## Third-party trademarks and educational use

All third-party product names, service names, and brand logos in `src/main/resources/static/images/logos/` remain the property and trademarks of their respective owners. They are used strictly for non-commercial educational identification in this university project, with no affiliation, sponsorship, or endorsement implied.
