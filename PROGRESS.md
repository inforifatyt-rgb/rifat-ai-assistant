# Progress — Rifat AI Assistant (Android)

## সিদ্ধান্ত
- আগে Android অ্যাপ, Windows PC ভার্সন পরে। Windows Python ভার্সন আলাদা ফোল্ডারে সংরক্ষিত আছে।
- Stack: Kotlin + Jetpack Compose + MVVM, Room/SQLite পরে, Retrofit/OkHttp পরে
- AI: প্রথমে Gemini free tier (Google AI Studio), Key অ্যাপে হার্ডকোড নয় — Settings-এ ইউজার বসাবে, EncryptedSharedPreferences/DataStore-এ থাকবে
- Build: CodeAssist (ফোনে) প্রধান, GitHub Actions (ক্লাউড) ব্যাকআপ

## Phase 1 — ডিভাইস যাচাই সম্পন্ন (2026-11-27)
- [x] আর্কিটেকচার ও টুল যাচাই (CodeAssist 3.45, GitHub Actions)
- [x] প্রজেক্ট গঠন, থিম (কালো/ডিপ নেভি, ইলেকট্রিক ব্লু, সায়ান), নেভিগেশন
- [x] Splash, Onboarding, Home স্ক্রিন
- [x] ডিভাইস যাচাই: HONOR 200 (ELI-AN00), MagicOS 10.0, Android 16, Snapdragon 7 Gen 3, RAM 12 GB (+12 GB Turbo), স্টোরেজ 512 GB (364.32 GB খালি) — চাহিদার চেয়ে অনেক ভালো
- [x] ইউজারের ফোনে CodeAssist ইনস্টল ও প্রজেক্ট খুলে চালানো — সফল (2026-11-27)
- [x] প্রথম APK বিল্ড সফল — Home স্ক্রিন চলছে (মাইক, লিখুন, পাঠান, AI চ্যাট, Settings/API Key, ভয়েস, মেমোরি, টুলস, AI টুলস সব দেখা যাচ্ছে)
- [x] বাগ ঠিক (2026-11-27): Build Failed — `mipmap/ic_launcher not found`। কারণ Manifest-এ আইকন ছিল, কিন্তু res/mipmap ফোল্ডারে কোনো আইকন ফাইল ছিল না। ঠিক করা হয়েছে: mdpi থেকে xxxhdpi পর্যন্ত ic_launcher.png ও ic_launcher_round.png যোগ করা হয়েছে। নতুন zip ডাউনলোড করে আবার খুলতে হবে।
- নোট: মডেল ELI-AN00 চায়না ভার্সন হতে পারে — Play Store আছে কি না ইউজারকে জানাতে হবে। না থাকলে GitHub Actions ক্লাউড বিল্ড ব্যবহার হবে।

## Phase 2 — কোড প্রস্তুত (আগে দেওয়া হবে না, Phase 1 চললে তবেই)
- [x] চ্যাট স্ক্রিন, ChatViewModel (MVVM), Gemini API (HttpURLConnection, Key কোডে নেই)
- [x] Settings স্ক্রিনে API Key + মডেল সেভ (DataStore, শুধু ফোনে থাকে)
- [x] হিস্ট্রি ফাইলে সেভ (শেষ ১০০ মেসেজ), এরর হ্যান্ডলিং বাংলায়
- [ ] ফোনে বিল্ড ও টেস্ট — Phase 1 যাচাইয়ের পর
- নোট: Retrofit/Room ইচ্ছে করে এখন ঢোকানো হয়নি, ফোনে বিল্ড হালকা রাখতে। পরে আসবে।
- [x] বাগ ঠিক (2026-11-27): Settings খুললে সেভ করা Key দেখা যেত না, তাই ইউজার মনে করছিলেন সেভ হয়নি। এখন স্ক্রিন খুললেই সেভ করা Key ডট (••••) হিসেবে দেখাবে, আর "Key সেভ আছে" লেখা আসবে। নতুন zip-এ এই ঠিক করা ফাইল আছে।
- [x] বাগ ঠিক ২ (2026-11-27): সেভ বোতাম চাপলে কোনো লেখা আসত না, তাই সেভ হলো কি না বোঝা যেত না। এখন চাপলেই "সেভ হচ্ছে..." আসবে, তারপর সেভ যাচাই করে "সেভ হয়েছে" বা ভুল হলে কারণসহ "সেভ হয়নি" দেখাবে। খালি Key নিয়ে চাপলে সতর্ক করবে।

## Phase 3 — কোড প্রস্তুত (আগে দেওয়া হবে না, Phase 1-2 চললে তবেই)
- [x] VoiceViewModel: SpeechRecognizer (bn-BD, English fallback), TextToSpeech (বাংলা চেষ্টা, না থাকলে English)
- [x] VoiceScreen: মাইক বোতাম, শুনছি/বলছি ইন্ডিকেটর, বলা থামান বোতাম
- [x] RECORD_AUDIO পারমিশন Manifest-এ (runtime-এ অনুমতি চাওয়া হবে)
- [ ] ফোনে বিল্ড ও টেস্ট — Phase 1-2 যাচাইয়ের পর
- নোট: Wake word (সবসময় শোনা) এখানে নেই — সেটা Phase 6-এর foreground service-এর কাজ।

## Phase 4 — কোড প্রস্তুত (আগে দেওয়া হবে না, Phase 1-3 চললে তবেই)
- [x] MemoryStore: ফোনেই তথ্য/নোট সেভ, দেখা, মুছা, সব মুছা
- [x] MemoryScreen: যোগ করা, মুছা, সব মুছা
- [ ] ফোনে বিল্ড ও টেস্ট — Phase 1-3 যাচাইয়ের পর

## Phase 5 — কোড প্রস্তুত (আগে দেওয়া হবে না, Phase 1-4 চললে তবেই)
- [x] AutomationHelper: অ্যাপ খোলা, সেটিংস, শেয়ার, ডায়ালার (শুধু খোলে, নিজে কল করে না), ওয়েবসাইট
- [x] ToolsScreen: প্রতিটা কাজের ফলাফল জানায় — OS না খুললে মিথ্যা সফল বলা হয় না
- [ ] ফোনে বিল্ড ও টেস্ট — Phase 1-4 যাচাইয়ের পর

## Phase 6 — কোড প্রস্তুত (আগে দেওয়া হবে না, Phase 1-5 চললে তবেই)
- [x] WebSearch: DuckDuckGo, ফ্রি, কোনো Key লাগে না
- [x] AiToolsScreen: ওয়েব সার্চ + অফলাইন ক্যালকুলেটর
- [ ] ফোনে বিল্ড ও টেস্ট — Phase 1-5 যাচাইয়ের পর
- নোট: ছবি/ভিডিও AI এখানে নেই — paid API লাগে, অনুমতি নিয়ে পরে যোগ হবে।

## Phase 7 — প্রস্তুত
- [x] RELEASE_CHECKLIST.md তৈরি (নিরাপত্তা, পারফরম্যান্স, টেস্ট, রিলিজ)
- [ ] ফোনে সব টেস্ট — Phase 1-6 যাচাইয়ের পর

## Social v1 — 2026-11-28 (নতুন, এই কপিতে)
- [x] নতুন ফোল্ডার `rifat-ai-assistant-android-social-v1/` — আসল প্রজেক্ট অপরিবর্তিত আছে, Phase 1-2-এর সব স্ক্রিন একই আছে
- [x] থিম: Dribbble Orb + Aurora মিলিয়ে — Deep Night ব্যাকগ্রাউন্ড, violet-magenta গ্রেডিয়েন্ট, জ্বলজ্বলে অর্ব (Home-এ ধীরে pulse করে), গ্লাস কার্ড, UI লেখা English; চ্যাটে বাংলা + English দুটোই চলে
- [x] Social Hub: Facebook, Instagram, LinkedIn, YouTube, TikTok — ৫টা প্ল্যাটফর্মের তালিকা, Connect বোতাম, Create Post, কিউ তালিকা (DRAFT / QUEUED / UPLOADING / POSTED / FAILED)
- [x] Create Post: caption, প্ল্যাটফর্ম টিক, ভিডিও বাছা (GetContent), পোস্ট করার আগে Preview, Post Now / Save to Queue
- [x] Offline queue: পোস্ট ফোনেই JSON ফাইলে সেভ হয়। নেট না থাকলে পোস্ট QUEUED থাকে, পোস্ট হয় না — নেট ফিরলে Retry করলে আবার চেষ্টা করে
- [x] ConnectAccountScreen: প্রতিটা প্ল্যাটফর্মে কী লগইন লাগবে, সহজ English ধাপে লেখা; Connect বোতাম এখনো আসল লগইন করে না, স্ট্যাটাস NOT_CONNECTED-ই থাকে — মিথ্যা লগইন নয়
- এখনো বাকি (আসল পোস্টের আগে লাগবে): প্রতিটা প্ল্যাটফর্মে আলাদা লগইন + অফিসিয়াল অনুমতি — Facebook: Meta লগইন + Page access; YouTube: Google OAuth + YouTube Data API + চ্যানেল; Instagram: Business অ্যাকাউন্ট + Facebook Page লিংক; TikTok: Developer approval + Content Posting API; LinkedIn: OAuth + পোস্টের অনুমতি। প্রথমে Facebook, তারপর YouTube, তারপর বাকিগুলো একটা একটা করে।
- সত্য কথা: Social v1-এ এখনো আসল পোস্ট হয় না — কানেক্টরগুলো ইচ্ছে করে stub, সফল বলে মিথ্যা বলে না। কোনো API Key/token কোডে নেই।
- [ ] ফোনে (CodeAssist) বিল্ড ও টেস্ট — APK এখনো বানানো হয়নি

## খরচের ধারণা
- Phase 1-2: ০ টাকা (Gemini free tier, CodeAssist ফ্রি, GitHub free)
- পরে বেশি ব্যবহারে: Gemini paid ~$1.50/১০ লাখ input token (Hydrogen), OpenAI আলাদা — ব্যবহারের আগে জানানো হবে
- ছবি/ভিডিও AI: বেশিরভাগ paid, Phase 6-এ আলাদা করে জানানো হবে

## Logo — 2026-11-28
- Rifat AI Assistant-এর নতুন লোগো অ্যাপ আইকন হিসেবে বসানো হয়েছে: জ্বলজ্বলে অর্ব, ভায়োলেট-ম্যাজেন্টা ও নীল গ্রেডিয়েন্ট, ভেতরে আলোর R, ডার্ক নেভি ব্যাকগ্রাউন্ড।
- ic_launcher.png ও ic_launcher_round.png — mdpi 48, hdpi 72, xhdpi 96, xxhdpi 144, xxxhdpi 192 — সব সাইজে বানানো হয়েছে। Manifest-এ android:icon="@mipmap/ic_launcher" আগেই ছিল, তাই নতুন কিছু বদলাতে হয়নি।
- লোগোর 512px PNG কপি: goals ফোল্ডারে rifat-ai-assistant-logo-512.png।

## Warnings ঠিক করা — 2026-11-28
- Build Succeeded হয়েছিল, শুধু 2টা Warning ছিল। দুটোই ঠিক করা হয়েছে:
  1. SocialScreen.kt: `post.error ?: ""` বাদ দিয়ে `post.error!!` — কারণ ওই লাইনের আগে null চেক করা আছে, তাই ?: দরকার ছিল না।
  2. VoiceViewModel.kt: পুরনো `Locale("bn", "BD")` বাদ দিয়ে `Locale.forLanguageTag("bn-BD")` — নতুন নিয়ম, বাংলা ভয়েস একইভাবে কাজ করবে।
- এরপর বিল্ডে Warning 0 আসার কথা।

## Cloud APK — 2026-11-28 (blocked, snapshot ready)
- GitHub account connected: inforifatyt-rgb. Repo `inforifatyt-rgb/rifat-ai-assistant` does not exist yet.
- Repo creation via the GitHub connector FAILED: `create_repository` returned 403 "Resource not accessible by integration" (the Muse GitHub App token cannot create repositories). The write was approved, the API refused it.
- Prepared and verified while waiting: launcher icons encoded as base64 text in `icons-b64/` (10 files, round-trip hashes match), `scripts/decode_icons.py` restores them (tested from a clean copy), `.github/workflows/build.yml` updated (Android SDK setup, Gradle 8.7 pinned, decode step before assembleDebug, APK published as release asset `v1.1-social-v1` + artifact). YAML is valid.
- Snapshot manifest ready: 53 text files, 368,749 bytes, no PNGs (`~/workspace/rifat-ai-assistant-android-social-v1-paths.txt`).
- Next step: the user creates the empty public repo `rifat-ai-assistant` on github.com (no README), then the snapshot can be pushed and the Actions build will run. No APK has been produced yet.
