-- English translations of the original Project 1 samples. Run against ai_hub_db.
-- Exact IDs, source links, and original field hashes protect edited and unrelated records.
SET NAMES utf8mb4;
START TRANSACTION;

UPDATE tutorials SET title = 'Make a music video from a chorus'
WHERE id = 1 AND video_embed_url = 'https://www.youtube.com/embed/bUXcEHiaJ6M'
  AND SHA2(title, 256) = '9e6b5c7eb26652d6e8cc4b72b9655b0abfc0bc8ac664198b46cef9c40ac6cf49';

UPDATE tutorials SET steps_content = 'Paste the prompt into ChatGPT. Read both choruses aloud, pick one, and revise any lines that are hard to sing.
Enter the revised lyrics in Suno and listen to two arrangements. Choose a tempo and mark where each line starts.
Prepare four clips you filmed and a recording you have permission to use. If your Suno plan allows downloads and your intended use, you can use that recording. You can also sing and record your own lyrics.
Place the audio on the CapCut timeline first. Cut your four clips at the line markers. Watch the CapCut demo if you’re new to the timeline.
Export an MP4 and listen with headphones. Watch it once more with the sound off to see whether the four shots still tell the story.'
WHERE id = 1 AND video_embed_url = 'https://www.youtube.com/embed/bUXcEHiaJ6M'
  AND SHA2(steps_content, 256) = '2260c8c6b8587c2bbfd92edfcd52b8bc8ef00eaef5c4827f1f5bc307065cb554';

UPDATE tutorials SET title = 'Animate a café photograph'
WHERE id = 2 AND video_embed_url = 'https://www.youtube.com/embed/OLWd5O1O66s'
  AND SHA2(title, 256) = 'b34ba8469095c96c68d494ae1f3c8808278cb395e108717d6a9058520dff1a56';

UPDATE tutorials SET prompt_text = 'Write three one-sentence motion descriptions in English for the same morning café photo. Keep the composition and colors. In the first, only steam moves. In the second, add a slow camera move. In the third, only the curtain stirs.'
WHERE id = 2 AND video_embed_url = 'https://www.youtube.com/embed/OLWd5O1O66s'
  AND SHA2(prompt_text, 256) = 'f46c3a60748a235e74b4edb6c0fe45c1670dca78af2b57546dc02fa3c15399cd';

UPDATE tutorials SET steps_content = 'Photograph a coffee cup by a window. Choose a sharp image with room above the cup for steam.
Paste the prompt into ChatGPT. Try the steam description first so you can isolate the movement of the subject.
Open an image-to-video tool available in your Runway account. Upload the photo and paste the description. The Runway demo shows how to add motion to a still.
Compare the first clip with the camera-movement version. In CapCut, trim any frames where the rim warps, then join the stable footage to the opening still.'
WHERE id = 2 AND video_embed_url = 'https://www.youtube.com/embed/OLWd5O1O66s'
  AND SHA2(steps_content, 256) = 'a58333a9d40fc91a35fc4d7e60f42f750757684b4f00f6b25ac0bf06299ab9da';

UPDATE tutorials SET title = 'Tell a three-shot story with Google Flow'
WHERE id = 3 AND video_embed_url = 'https://www.youtube.com/embed/9nVEfjmDlVk'
  AND SHA2(title, 256) = '8cc83b1c9e5515f1b966c7801f22baa6a51d2d24ad8bb0836cfc182214d478dd';

UPDATE tutorials SET prompt_text = 'Storyboard a silent short about a yellow umbrella left at a bus stop. Use a wide shot, a medium shot, and a close-up. For each, write an English prompt describing the subject, action, and light. Keep the umbrella color and dusk setting consistent.'
WHERE id = 3 AND video_embed_url = 'https://www.youtube.com/embed/9nVEfjmDlVk'
  AND SHA2(prompt_text, 256) = '339d636a4deff65bbbb370183c62197ab9500d13cb22567216c8493798c77484';

UPDATE tutorials SET steps_content = 'Generate three prompts with ChatGPT. Read them in sequence to check the umbrella’s position, light direction, and order of events.
Create a Flow project and start with the wide shot. Reuse the umbrella description for the next two shots. Check your available credits before each generation.
Review the cut between each pair of shots. If the umbrella changes color, revise that shot’s description before editing.
Assemble the clips in CapCut, cutting when the action changes direction. Export a preview and ask someone to retell the story after watching it muted.'
WHERE id = 3 AND video_embed_url = 'https://www.youtube.com/embed/9nVEfjmDlVk'
  AND SHA2(steps_content, 256) = '7754ec1ed3dd38ad0e72b586b74401b429dc3ed07c530a8c91824fbf0ed45778';

UPDATE tutorials SET title = 'Compose a duet for Vietnamese zither and bamboo flute'
WHERE id = 4 AND video_embed_url = 'https://www.youtube.com/embed/Vfai49qhluA'
  AND SHA2(title, 256) = 'a9ef97dd79bb18b07d23885e3ea43ea849ae5f8e32afa3a22c61e7192aa7b623';

UPDATE tutorials SET prompt_text = 'Write two English descriptions of a one-minute instrumental inspired by a garden after rain. Have a plucked Vietnamese zither and a bamboo flute trade phrases at a slow tempo. Change only which instrument enters first.'
WHERE id = 4 AND video_embed_url = 'https://www.youtube.com/embed/Vfai49qhluA'
  AND SHA2(prompt_text, 256) = '7f75ae43c3161750277ba1dc15d3d049b01de8b85702f1f5deadc30558f86c3d';

UPDATE tutorials SET steps_content = 'Run the prompt in ChatGPT and note the opening instrument in each version. Remove details that would be hard to hear in one minute.
Enter the two descriptions separately in Suno and select instrumental mode if available. The Suno demo introduces its music generation modes.
Listen to the first 15 seconds of each version. Mark where the flute answers the zither most clearly. Adjust the prompt if the instruments compete.
Save the link to your chosen version with one sentence explaining your choice. Use the Free plan for personal, noncommercial practice.'
WHERE id = 4 AND video_embed_url = 'https://www.youtube.com/embed/Vfai49qhluA'
  AND SHA2(steps_content, 256) = '2a4d76b8e8f4a6748fb150a9fbf15ddd4e183078a3e53a9c99abb8eb4ab2b458';

UPDATE tutorials SET title = 'Isolate a backing track to practice singing in time'
WHERE id = 5 AND video_embed_url = 'https://www.youtube.com/embed/nxri8JwkJtk'
  AND SHA2(title, 256) = 'eda93733e51612e7b6f4724847ffe04f5fd63a55044652b0db5201cece6ac30f';

UPDATE tutorials SET prompt_text = 'Create a five-minute practice plan for four bars of a chorus at [BPM] BPM. I tend to come in late at [position]. Divide practice into three rounds: count aloud, hum the melody, then sing the full line. Give a target BPM for each round.'
WHERE id = 5 AND video_embed_url = 'https://www.youtube.com/embed/nxri8JwkJtk'
  AND SHA2(prompt_text, 256) = '9a8e229471baec85349f45ffe8f71dfb646572aff1ec20dde8e82cea943b2e03';

UPDATE tutorials SET steps_content = 'Choose a vocal and instrumental recording you own or have permission to process. Mark the four bars you want to practice.
Upload it to Moises and separate the vocals and backing. Turn the vocals down to hear the entry clearly and note the tempo.
Insert the tempo and your late entry point into the prompt and send it to ChatGPT. Start slowly and raise the tempo across the three rounds.
Record the final round on your phone. Compare your first syllable with the backing beat and note one change for next time.'
WHERE id = 5 AND video_embed_url = 'https://www.youtube.com/embed/nxri8JwkJtk'
  AND SHA2(steps_content, 256) = '7d413b6c4028bc48b43ab9060f80c8b0f60a4f09ec40a72637e63546a8e1e89c';

UPDATE ai_deals SET free_method = 'Create a project on CapCut’s free plan and use its basic editing tools. For iOS upgrades, the Vietnamese App Store listing gives a Standard Monthly price of VND 117,000 per month.'
WHERE id = 1 AND tool_name = 'CapCut' AND deal_link = 'https://apps.apple.com/vn/app/capcut-video-photo-editor/id1500855883'
  AND SHA2(free_method, 256) = 'c76ee3c8d4aed6ca894648e6f8f859c5830ad7566b773a58fd4ff83a3e858ea3';

UPDATE ai_deals SET free_method = 'Select Start Free on Runway for a one-time allocation of 125 credits. Check which models you can use before generating a clip. The Vietnamese App Store listing gives a Standard Monthly price of VND 499,000.'
WHERE id = 2 AND tool_name = 'Runway' AND deal_link = 'https://apps.apple.com/vn/app/runway-ai-image-video/id1665024375'
  AND SHA2(free_method, 256) = '77bf2d8c6dfbfceb6be20a6a60d1ab02370d30a9bcaf72ea772a8b87c408c8d5';

UPDATE ai_deals SET free_method = 'Sign in to Flow in a supported region with a Google account for someone aged 18 or older. Nonsubscribers receive 50 daily credits for basic features. In Vietnam, free-plan videos carry a watermark.'
WHERE id = 3 AND tool_name = 'Google Flow' AND deal_link = 'https://support.google.com/flow/answer/16353333?hl=vi'
  AND SHA2(free_method, 256) = '53b997b2d559eef20147a3801723b67eaaea0c80a59b719d70787e904c0e3117';

UPDATE ai_deals SET free_method = 'Select Start free to create an account. The comparison lists zero monthly credits on Free and supports separately purchased credits. Check your balance before generating video. Free does not include a commercial license.'
WHERE id = 4 AND tool_name = 'Pika' AND deal_link = 'https://pika.art/pricing'
  AND SHA2(free_method, 256) = 'fb9d7e875e3cc42bb302378bc3de6fea8198bc6dc43f85374a842871930a4242';

UPDATE ai_deals SET free_method = 'Select Get started under Free on HeyGen. The plan allows three watermarked videos per month, each up to one minute long. The Vietnamese iOS listing gives a HeyGen Creator Credit Monthly price of VND 899,000.'
WHERE id = 5 AND tool_name = 'HeyGen' AND deal_link = 'https://apps.apple.com/vn/app/ai-video-generator-heygen/id6711356409'
  AND SHA2(free_method, 256) = '654b75748f0157a7071c1f38a11fe696ae733e4e4d50c491ac6891f3002ef2f9';

UPDATE ai_deals SET free_method = 'Sign in to Suno to create music with 50 Free credits renewed daily. Share links for personal, noncommercial practice. Trial downloads vary by account. Check your library before exporting.'
WHERE id = 6 AND tool_name = 'Suno' AND deal_link = 'https://help.suno.com/en/articles/9601601'
  AND SHA2(free_method, 256) = '0875ea7cec92081a3877acbef05c4424fb30b832891c5a6902fcf257af00ffd0';

UPDATE ai_deals SET free_method = 'Upload a recording you have permission to use to Moises Free. Choose two- or four-track separation. The Vietnamese App Store lists several Premium Monthly offers, starting at VND 89,000. Check the price shown to your account.'
WHERE id = 7 AND tool_name = 'Moises' AND deal_link = 'https://apps.apple.com/vn/app/moises-ai-the-musicians-app/id1515796612'
  AND SHA2(free_method, 256) = 'd9cdb0163a9d55a8b80c02fd5e4a19ce28b54ee3ef5ca0c2b6faec1e6ba6a904';

UPDATE ai_deals SET free_method = 'Register for AIVA’s individual Free plan. It allows three downloads per month for noncommercial use. Credit AIVA when using the work.'
WHERE id = 8 AND tool_name = 'AIVA' AND deal_link = 'https://www.aiva.ai/'
  AND SHA2(free_method, 256) = '6dad6c7a77613579c180c8ab894fc2f2fe46a68683d5ee99fa14738bd4d51e63';

UPDATE ai_deals SET free_method = 'Select Free in ElevenCreative, open Text to Speech, and enter a short passage. Free includes 10,000 credits per month. Check usage rights before publishing commercially.'
WHERE id = 9 AND tool_name = 'ElevenLabs' AND deal_link = 'https://elevenlabs.io/pricing'
  AND SHA2(free_method, 256) = '7dd3a636afff5b135f54c9544b94c487f079d1ca1a80da6420327e47892f9168';

UPDATE ai_deals SET free_method = 'Register for the Free plan and try a basic Vietnamese AI voice with a short passage. Check your remaining points before converting the full text.'
WHERE id = 10 AND tool_name = 'Vbee AIVoice' AND deal_link = 'https://vbee.vn/vi/pricing'
  AND SHA2(free_method, 256) = '51f1c8c797902ff339f6358e6d3d3f51359cfc2ef43dc0bc8fe8cf0c78fe0076';

COMMIT;
