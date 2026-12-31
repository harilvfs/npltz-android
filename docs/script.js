(function () {
  var root = document.documentElement;

  /* ------------------------------------------------ language */

  var NE = {
    skip: "सामग्रीमा जानुहोस्",
    nav_features: "विशेषताहरू",
    nav_screenshots: "स्क्रिनसट",
    nav_themes: "थिम",
    nav_guide: "गाइड",
    nav_changelog: "परिवर्तन",
    menu: "मेनु",

    hero_eyebrow: "एन्ड्रोइडका लागि विक्रम संवत् पात्रो",
    hero_h1: "नेपाली पात्रो, अनावश्यक कुरा बिना।",
    hero_lede:
      "Npltz ले आजको वि.सं. मिति, त्यससँग मिल्ने ई.सं. मिति, कार्यक्रम र सम्झनाहरू सानो, नेटिभ एन्ड्रोइड एपमा देखाउँछ। कुनै साइन इन छैन, कुनै लोडिङ छैन, कुनै ट्र्याकिङ छैन।",
    cta_download: "APK डाउनलोड",
    cta_source: "स्रोत हेर्नुहोस्",
    fineprint:
      "एन्ड्रोइड 5.0 वा माथि। निःशुल्क र खुला स्रोत, GPL-3.0। Material 3 मा बनेको।",

    stat_free_n: "निःशुल्क",
    stat_free_l: "खुला स्रोत एप",
    stat_off_n: "अफलाइन पात्रो",
    stat_off_l: "नेटवर्क केवल अद्यावधिकका लागि",
    stat_years_n: "1975 देखि 2100",
    stat_years_l: "वि.सं. वर्षहरू भित्रै",
    stat_themes_n: "9 थिम",
    stat_themes_l: "Material You रंगहरू",

    feat_eyebrow: "विशेषताहरू",
    feat_h2: "पात्रो मात्र, अरु केही होइन।",
    feat_lede:
      "विक्रम संवत् मितिहरू ट्र्याक गर्न आवश्यक सबै कुरा, र अनावश्यक केही पनि होइन।",
    card1_t: "महिना र वर्ष दृश्य",
    card1_d:
      "पूरै वि.सं. महिना वा वर्ष हेर्नुहोस्। हरेक दिनमुनि त्यससँग मिल्ने ई.सं. मिति देखाउन सकिन्छ।",
    card2_t: "दिनको विवरण",
    card2_d:
      "कुनै पनि मिति खोलेर हप्ता नम्बर, बाँकी दिन र वर्षको प्रगति एकै नजरमा हेर्नुहोस्।",
    card3_t: "कार्यक्रम र टिप्पणी",
    card3_d: "मितिमा कार्यक्रम र टिप्पणी जोड्नुहोस्, चाहेमा सम्झना समय पनि।",
    card4_t: "सूचनाहरू",
    card4_d:
      "चाहेमा आजको मिति सधैं सूचनामा राख्ने स्थायी सूचना।",
    card5_t: "होम स्क्रिन विजेट",
    card5_d:
      "मिति, महिना र अभिवादन विजेट, सबै तपाईंको हालको थिममा।",
    card6_t: "थिम, आइकन र अक्षर",
    card6_d:
      "नौ रंग थिम, चार एप आइकन शैली, चार अक्षर आकार, अंग्रेजी र नेपाली लिपि।",

    also_title: "अन्य सुविधाहरू",
    also_search:
      "वि.सं. वर्ष, महिना वा पूरा मितिबाट खोज्नुहोस्: 2083, 2083-07 वा 2083-07-16।",
    also_colors: "शनिबार रातो, आइतबार पहेँलो, र आजको दिनको स्पष्ट चिन्ह।",
    also_ad:
      "ई.सं. मिति पात्रोमा मात्र वा एप, विजेट र सूचनाहरूमा लुकाउनुहोस्।",
    also_newyear:
      "दुवै नयाँ वर्षका लागि पात्रोमा चिन्ह, अभिवादन र सूचना: बैशाख १ (नेपाली) र जनवरी १ (ग्रेगोरियन)।",
    also_clock: "होम स्क्रिनमा प्रत्यक्ष नेपालको समय घडी र व्यक्तिगत अभिवादन।",
    also_past:
      "बितेका मितिमा नयाँ कार्यक्रम राख्न मिल्दैन, तर पहिलेका कार्यक्रम सम्पादन गर्न मिल्छ।",
    also_backup:
      "दैनिक स्वतः ब्याकअप र समय सेट गर्नुहोस्, ब्याकअप फोल्डर (एन्ड्रोइड 10 वा नयाँमा Download/Npltz) हेर्नुहोस्, र सेटिङसहित कार्यक्रम, टिप्पणी र सम्झनाहरू कुनै पनि फाइलबाट निर्यात वा रिस्टोर गर्नुहोस्। तल जान्नैपर्ने कुरा हेर्नुहोस्।",
    also_more:
      "पोर्ट्रेट र ल्यान्डस्केप लेआउट; सेटिङ्समा अपडेट जाँचेर नयाँ APK डाउनलोड गरी इन्स्टलर सिधै खोल्न मिल्छ।",

    privacy_t: "डिजाइनदेखि नै अफलाइन",
    privacy_p:
      "वि.सं. पात्रोको डाटा एपभित्रै समावेश गरिएको छ, जसले 1975 देखि 2100 वि.सं. समेट्छ। कुनै खाता छैन, विज्ञापन छैन, एनालिटिक्स छैन, र ट्र्याकर छैन। अद्यावधिक जाँच्नुहोस् थिच्दा मात्र एपले GitHub Releases को फिड पढ्छ र नयाँ APK डाउनलोड गर्छ।",
    chip_ads: "विज्ञापन छैन",
    chip_trackers: "ट्र्याकर छैन",
    chip_signin: "साइन इन छैन",

    shots_eyebrow: "स्क्रिनसट",
    shots_h2: "हरेक स्क्रिन, तपाईंकै थिममा।",
    shots_lede:
      "तलको थिम फेर्दा पूरै एपको रंग फेरिन्छ, महिना ग्रिडदेखि सेटिङ्स पृष्ठसम्म।",
    cap_month: "महिना दृश्य",
    cap_year: "वर्ष दृश्य",
    cap_day: "दिनको विवरण",
    cap_events: "कार्यक्रम र टिप्पणी",
    cap_widgets: "विजेट",
    cap_notifications: "सूचना",
    cap_intro: "स्वागत परिचय",
    rail_note: "स्क्रिनसटहरू पूर्वनिर्धारित Catppuccin Mocha थिममा छन्।",
    mockup_credit: "फोन मोकअप boxmock (Pixel 9 Pro) बाट रेन्डर गरिएका हुन्।",

    themes_eyebrow: "थिम",
    themes_h2: "नौ थिम। एउटा छान्नुहोस्।",
    themes_lede:
      "यी एपसँगै आउने रंगहरू हुन्। कुनै रंगमा क्लिक गर्नुहोस्, यो पृष्ठ पनि त्यही रंगमा फेरिन्छ। तपाईंको छनोट यो ब्राउजरमा सम्झिन्छ।",

    dl_h2: "Npltz लिनुहोस्",
    dl_p:
      "एन्ड्रोइड 5.0 वा माथिका लागि। हस्ताक्षरित APK GitHub Releases बाट डाउनलोड गर्नुहोस् र SHA-256 चेकसमबाट जाँच्नुहोस्। इन्स्टल गरेपछि Settings, Check for updates बाटै सिधै अद्यावधिक गर्न सक्नुहुन्छ।",
    qr_caption: "डाउनलोड गर्न स्क्यान गर्नुहोस्",
    cta_releases: "सबै रिलिज",

    guide_eyebrow: "गाइड",
    guide_h2: "तपाईंलाई चाहिने बाँकी सबै कुरा।",
    guide_lede:
      "नियन्त्रणहरू, यन्त्र सम्बन्धी टिप्पणी, एप कसरी बनाउने र पात्रो डाटा कहाँबाट आउँछ।",
    controls_t: "नियन्त्रणहरू",
    ctl_month_a: "महिना फेर्न",
    ctl_month_b: "बायाँ वा दायाँ स्वाइप गर्नुहोस्, वा तीरमा थिच्नुहोस्",
    ctl_view_a: "महिना वा वर्ष दृश्य",
    ctl_view_b: "Month वा Year ट्याबमा थिच्नुहोस्",
    ctl_day_a: "दिन खोल्न",
    ctl_day_b: "कुनै मितिमा थिच्नुहोस्",
    ctl_today_a: "आजमा जान",
    ctl_today_b: "Today मा थिच्नुहोस्",
    ctl_search_a: "वि.सं. मिति खोज्न",
    ctl_search_b: "Search मा थिच्नुहोस्",
    ctl_settings_a: "सेटिङ्स, बारेमा र लिंक",
    ctl_settings_b: "गियर बटनमा थिच्नुहोस्",
    ctl_back_a: "वर्ष दृश्यबाट फर्कन",
    ctl_back_b: "एन्ड्रोइड ब्याक, वा Month ट्याब",
    notes_t: "जान्नैपर्ने कुरा",
    note_android:
      "न्यूनतम एन्ड्रोइड 5.0 (API 21); API 35 मा लक्षित र कम्पाइल गरिएको। एपले Material Components 1.13 र पुरानो एन्ड्रोइडमा java.time का लागि Java API desugaring प्रयोग गर्छ।",
    note_storage:
      "कार्यक्रम, टिप्पणी र सेटिङ्स यन्त्रमै भण्डारण हुन्छन्। एन्ड्रोइड 10 वा नयाँमा Npltz ले Download/Npltz मा दैनिक ब्याकअप राख्न सक्छ, र ब्याकअप र रिस्टोरबाट एप हटाएपछि वा अर्को फोनमा फाइल निर्यात वा आयात गर्न सकिन्छ। एपको डाटा खाली गर्दा हालको एप डाटा हट्छ।",
    note_updates:
      "इन्स्टल गरेपछि Npltz ले Settings, Check for updates बाटै नयाँ संस्करण जाँचेर सिधै अद्यावधिक गर्छ। इन्स्टल हुने APK त्यही release key ले हस्ताक्षर गरिएको हुन्छ, त्यसैले अद्यावधिक गर्दा तपाईंका घटना र सेटिङहरू सुरक्षित रहन्छन्।",
    note_perms:
      "एन्ड्रोइड 12 वा नयाँले सम्झनाका लागि सूचना र exact alarm अनुमति माग्न सक्छ।",
    note_widgets:
      "विजेटहरू मध्यरातमा (अभिवादन विजेट हरेक घण्टा) र सेटिङ्स फेरिएपछि ताजा हुन्छन्। केही लन्चरमा एप अपडेटपछि विजेट रिसाइज वा फेरि थप्नुपर्ने हुन सक्छ।",
    note_battery:
      "ब्याट्री कडाइ गर्ने फोनहरूमा (MIUI, HyperOS, ColorOS, OxygenOS, Vivo, Realme, Samsung आदि) Npltz का लागि Autostart सक्रिय गर्नुहोस्, सामान्यतया Settings → Apps वा Permissions मुनि। नभए सिस्टमले पृष्ठभूमिमा विजेट अपडेट र सम्झना अलार्म रोक्छ, त्यसैले रिबुटपछि एप नखोलेसम्म विजेट र सम्झना सुरु नहुन सक्छन्।",
    note_font: "Inter मा टाइपसेट,",
    note_font2:
      "SIL Open Font License अन्तर्गत; इजाजतपत्रको पाठ एपसँगै assets/fonts/Inter-OFL.txt मा छ।",
    note_signing:
      "Releases बाट आउने APK हरू परियोजनाको release key ले हस्ताक्षर गरिएका हुन्छन्। परिमार्जित बिल्ड बाँड्नुभए आफ्नै release key सहित बिल्ड गर्नुहोस्।",
    build_t: "स्रोतबाट बिल्ड गर्नुहोस्",
    build_lead:
      "बिल्ड स्क्रिप्ट लिनक्स, म्याकओएस र विन्डोजमा चल्छ। तपाईंको सिस्टममा यी निर्भरता मात्र इन्स्टल भएको हुनुपर्छ:",
    build_req_t: "आवश्यकताहरू",
    req_jdk: "JDK 17 वा नयाँ",
    req_sdk: "Android SDK: platform 35, build-tools 36.0.0 र platform-tools",
    req_py: "python3",
    req_adb:
      "adb (platform-tools), build.py --install ले इन्स्टल गर्न चाहेमा मात्र",
    build_sdk_t: "SDK कहाँ पाउने",
    sdk_arch:
      "sudo pacman -S jdk17-openjdk python android-tools चलाउनुहोस्, त्यसपछि AUR बाट SDK इन्स्टल गर्नुहोस् (android-sdk, android-sdk-build-tools, android-sdk-platform-tools) वा Android Studio को SDK Manager प्रयोग गर्नुहोस्।",
    sdk_other_t: "अन्य लिनक्स वितरणहरू:",
    sdk_other:
      "आफ्नो वितरणको रिपोजिटरीबाटै ती प्याकेजहरू इन्स्टल गर्नुहोस्, वा Android Studio प्रयोग गर्नुहोस्।",
    sdk_winmac:
      "सजिलो तरिका Android Studio को SDK Manager हो। SDK सामान्यतया %LOCALAPPDATA%\\Android\\Sdk (Windows) वा ~/Library/Android/sdk (macOS) मा रहन्छ, जुन build.py ले आफैं खोज्छ।",
    sdk_env:
      "SDK अन्यत्र छ भने ANDROID_HOME लाई SDK रुट (platforms/ र build-tools/ भएको फोल्डर) मा देखाउनुहोस्:",
    build_apk_t: "APK बिल्ड गर्न",
    build_after:
      "पहिलो बिल्डले Gradle 8.13 र Material निर्भरता डाउनलोड गर्छ, पात्रो तालिका बनाउँछ, JVM परीक्षण चलाउँछ र debug APK बनाउँछ। APK debug-sign गरिएको र सिधै इन्स्टल गर्न तयार हुन्छ।",
    build_fast:
      "छिटो debug बिल्डका लागि --fast प्रयोग गर्नुहोस्, यसले सिधै ./gradlew assembleDebug चलाउँछ र परीक्षण छोड्छ। यो --install सँग पनि चल्छ, जस्तै python3 build.py --fast --install।",
    build_gradle: "Gradle सिधै पनि चलाउन सक्नुहुन्छ:",
    build_expected: "अपेक्षित परीक्षण नतिजा:",
    data_t: "डाटा र तर्क",
    data_p1a: "रस्ट परियोजनाको",
    data_p1b:
      "बाट कपी गरिएको हो। tools/gen_calendar_data.py ले बिल्डको बेला यसलाई CalendarData.java तालिकामा बदल्छ।",
    data_p2a: "CalendarLogic.java मा भएको रूपान्तरण कोड",
    data_p2b:
      "बाट पोर्ट गरिएको हो र त्यही AD epoch (1918-04-13) र दुईतर्फी महिना-तालिका हिँडाइ प्रयोग गर्छ।",
    data_p3:
      "Npltz for Android परियोजनाको फोन पक्ष हो। यो Java views, Material 3 components र generated तालिका प्रयोग गर्छ, त्यसैले एपले कहिल्यै JSON पार्स गर्दैन र रनटाइममा Rust बाइनरी चाहिँदैन।",
    data_p4a:
      "तालिकाले 1975 देखि 2100 वि.सं. समेट्छ। 1975–2090 रस्ट परियोजनाको डाटाबाट आएका हुन्; 2091–2100 सार्वजनिक",
    data_p4b:
      "डाटासेटबाट थप गरिएका अनुमानित मिति हुन्, आधिकारिक रूपमा प्रकाशित पात्रो मिति होइनन्। tools/CoreTest.java ले रस्ट परीक्षणका सन्दर्भ मितिहरू जाँच्छ र हरेक महिनाको पहिलो र अन्तिम दिन राउन्डट्रिप गर्छ।",
    contribute_t: "बग रिपोर्ट र योगदान",
    contribute_p1a:
      "यो मेरो पहिलो एन्ड्रोइड एप हो, त्यसैले कुनै बग भेट्नुभयो भने कृपया रिपोर्ट गर्नुहोस्।",
    contribute_p1b:
      "मा issue खोल्नुहोस्, वा Settings, Report a bug प्रयोग गर्नुहोस्: मेल विकल्पले तपाईंको यन्त्र विवरण सहितको बग रिपोर्ट टेम्प्लेट भरिएको मेल एप खोल्छ।",
    contribute_p2:
      "Npltz for Android मा योगदान गर्न सक्नुहुन्छ, तर के गर्दै हुनुहुन्छ त्यो थाहा पाउनुहोस्। PR छोटो र स्पष्ट राख्नुहोस्: के फेरियो, किन फेरियो र कसरी परीक्षण गर्नुभयो बताउनुहोस्। एउटै PR मा असम्बन्धित परिवर्तन नराख्नुहोस्, र ठूला परिवर्तनका लागि पहिले issue खोल्नुहोस्। PR अघि python3 build.py चलाउनुहोस्; UI परिवर्तनमा स्क्रिनसट वा छोटो रेकर्डिङ संलग्न गर्नुहोस्।",
    contribute_p3: "सहभागी हुँदा तपाईं",
    contribute_p3b: " पालना गर्न सहमत हुनुहुन्छ।",
    contribute_p4:
      "रिलिज नोटहरू conventional commits बाट git-cliff ले बनाउँछ। पूरा इतिहास",
    contribute_p5:
      "मा छ; feat:, fix:, perf: जस्ता conventional commit सन्देश प्रयोग गर्नुहोस् ताकि तपाईंका परिवर्तन चेन्जलगमा परून्।",

    foot_brand1: "नेपाली मितिहरू, शान्त रूपमा।",
    foot_brand2: "नेपालमा बनेको।",
    foot_download: "डाउनलोड",
    foot_latest: "पछिल्लो रिलिज",
    foot_apk: "सिधा APK",
    foot_sum: "चेकसम",
    foot_learn: "थप जान्न",
    foot_build: "स्रोतबाट बिल्ड",
    foot_calendar: "पात्रो डाटा",
    foot_project: "परियोजना",
    foot_source: "स्रोत कोड",
    foot_changelog: "परिवर्तनहरू",
    foot_license: "इजाजतपत्र",
    foot_bugs: "बग रिपोर्ट",
    foot_author: "लेखक",
    foot_email: "इमेल",
    foot_terminal: "टर्मिनलका लागि npltz",
    foot_copy: "हरि चालिसे। GPL-3.0।",

    meta_title: "Npltz | एन्ड्रोइडका लागि नेपाली (विक्रम संवत्) पात्रो",
    meta_desc:
      "Npltz एन्ड्रोइडका लागि सफा, अफलाइन नेपाली (विक्रम संवत्) पात्रो हो, विजेट, कार्यक्रम र नौ थिमसहित। निःशुल्क, विज्ञापन छैन, ट्र्याकिङ छैन; नेटवर्क केवल वैकल्पिक अद्यावधिक जाँचका लागि।",

    aria_nav: "मुख्य",
    aria_lang: "भाषा",
    aria_themes: "रंग थिम",
    aria_github: "Npltz GitHub मा",
    aria_back_top: "माथि जानुहोस्"
  };

  var i18nNodes = Array.prototype.slice.call(document.querySelectorAll("[data-i18n]"));
  var i18nAria = Array.prototype.slice.call(document.querySelectorAll("[data-i18n-aria]"));
  var baseText = new Map();
  var baseAria = new Map();

  i18nNodes.forEach(function (el) {
    baseText.set(el, el.textContent);
  });
  i18nAria.forEach(function (el) {
    baseAria.set(el, el.getAttribute("aria-label") || "");
  });

  var baseTitle = document.title;
  var metaDesc = document.querySelector('meta[name="description"]');
  var baseDesc = metaDesc ? metaDesc.getAttribute("content") : "";
  var langButtons = document.querySelectorAll("[data-lang]");
  var langSwitch = document.querySelector(".lang-switch");
  var langThumb = langSwitch ? langSwitch.querySelector(".lang-thumb") : null;

  function moveLangThumb(lang) {
    if (!langThumb) return;
    var active = null;
    langButtons.forEach(function (button) {
      if (button.dataset.lang === lang) active = button;
    });
    if (!active) return;
    var box = langSwitch.getBoundingClientRect();
    var target = active.getBoundingClientRect();
    var border = parseFloat(window.getComputedStyle(langSwitch).borderLeftWidth) || 0;
    langThumb.style.width = target.width + "px";
    langThumb.style.transform =
      "translateX(" + Math.round(target.left - box.left - border - 2) + "px)";
    window.requestAnimationFrame(function () {
      langSwitch.classList.add("is-ready");
    });
  }

  function applyLang(lang, remember) {
    var ne = lang === "ne";
    root.lang = ne ? "ne" : "en";

    i18nNodes.forEach(function (el) {
      var key = el.getAttribute("data-i18n");
      el.textContent = ne && NE[key] ? NE[key] : baseText.get(el);
    });

    i18nAria.forEach(function (el) {
      var key = el.getAttribute("data-i18n-aria");
      el.setAttribute("aria-label", ne && NE[key] ? NE[key] : baseAria.get(el));
    });

    langButtons.forEach(function (button) {
      button.setAttribute("aria-pressed", button.dataset.lang === lang ? "true" : "false");
    });

    document.title = ne ? NE.meta_title : baseTitle;
    if (metaDesc) metaDesc.setAttribute("content", ne ? NE.meta_desc : baseDesc);

    var toTop = document.getElementById("to-top");
    if (toTop) toTop.title = ne ? NE.aria_back_top : "Back to top";

    if (remember) {
      try {
        localStorage.setItem("npltz-lang", lang);
      } catch (e) {}
    }

    moveLangThumb(lang);
  }

  langButtons.forEach(function (button) {
    button.addEventListener("click", function () {
      applyLang(button.dataset.lang, true);
    });
  });

  var savedLang = "en";
  try {
    savedLang = localStorage.getItem("npltz-lang") === "ne" ? "ne" : "en";
  } catch (e) {}
  applyLang(savedLang, false);

  if (document.fonts && document.fonts.ready) {
    document.fonts.ready.then(function () {
      moveLangThumb(root.lang);
    });
  }

  /* ------------------------------------------------ mobile menu */

  var navToggle = document.getElementById("nav-toggle");
  var navLinks = document.getElementById("nav-links");

  function setNavOpen(open) {
    if (!navToggle || !navLinks) return;
    navToggle.setAttribute("aria-expanded", open ? "true" : "false");
    navLinks.classList.toggle("is-open", open);
  }

  if (navToggle && navLinks) {
    navToggle.addEventListener("click", function () {
      setNavOpen(navToggle.getAttribute("aria-expanded") !== "true");
    });

    navLinks.querySelectorAll("a").forEach(function (link) {
      link.addEventListener("click", function () {
        setNavOpen(false);
      });
    });

    document.addEventListener("click", function (event) {
      if (navToggle.getAttribute("aria-expanded") !== "true") return;
      if (!navToggle.contains(event.target) && !navLinks.contains(event.target)) {
        setNavOpen(false);
      }
    });

    document.addEventListener("keydown", function (event) {
      if (event.key === "Escape" && navToggle.getAttribute("aria-expanded") === "true") {
        setNavOpen(false);
        navToggle.focus();
      }
    });

    var desktopNavQuery = window.matchMedia("(min-width: 881px)");
    function closeNavOnDesktop(event) {
      if (event.matches) setNavOpen(false);
    }
    if (desktopNavQuery.addEventListener) desktopNavQuery.addEventListener("change", closeNavOnDesktop);
    else desktopNavQuery.addListener(closeNavOnDesktop);
  }

  /* ------------------------------------------------ theme */

  var themeColor = document.querySelector('meta[name="theme-color"]');
  var buttons = document.querySelectorAll("[data-set-theme]");
  var themePreview = document.getElementById("theme-home-preview");

  function apply(theme, remember) {
    root.dataset.theme = theme;
    if (themePreview) {
      themePreview.src = "screens/web/theme-" + theme + ".webp";
    }
    buttons.forEach(function (button) {
      button.setAttribute(
        "aria-pressed",
        button.dataset.setTheme === theme ? "true" : "false"
      );
    });
    if (themeColor) {
      var surface = getComputedStyle(root).getPropertyValue("--surface").trim();
      if (surface) themeColor.setAttribute("content", surface);
    }
    if (remember) {
      try {
        localStorage.setItem("npltz-theme", theme);
      } catch (e) {}
    }
  }

  buttons.forEach(function (button) {
    button.addEventListener("click", function () {
      apply(button.dataset.setTheme, true);
    });
  });

  var current = root.dataset.theme;
  var known = false;
  buttons.forEach(function (button) {
    if (button.dataset.setTheme === current) known = true;
  });
  apply(known ? current : "catppuccin-mocha", false);

  var year = document.getElementById("year");
  if (year) year.textContent = String(new Date().getFullYear());

  var header = document.querySelector(".site-header");
  var toTop = document.getElementById("to-top");
  var doc = document.documentElement;
  var pending = false;
  var maxScroll = 0;
  var nativeProgress =
    !!window.CSS &&
    !!CSS.supports &&
    CSS.supports("animation-timeline: scroll(root block)");

  function measure() {
    maxScroll = doc.scrollHeight - window.innerHeight;
  }

  function onScroll() {
    var top = window.scrollY || doc.scrollTop || 0;
    if (header && !nativeProgress) {
      var progress = maxScroll > 0 ? Math.min(1, top / maxScroll) : 0;
      header.style.setProperty("--scroll-progress", progress.toFixed(4));
    }
    if (toTop) toTop.classList.toggle("is-visible", top > 560);
    pending = false;
  }

  window.addEventListener(
    "scroll",
    function () {
      if (!pending) {
        pending = true;
        window.requestAnimationFrame(onScroll);
      }
    },
    { passive: true }
  );
  window.addEventListener(
    "resize",
    function () {
      measure();
      onScroll();
      moveLangThumb(root.lang);
    },
    { passive: true }
  );
  window.addEventListener("load", function () {
    measure();
    onScroll();
    moveLangThumb(root.lang);
  });
  if ("ResizeObserver" in window) {
    new ResizeObserver(measure).observe(document.body);
  }
  measure();
  onScroll();

  if (toTop) {
    toTop.addEventListener("click", function () {
      var reduce = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
      window.scrollTo({ top: 0, behavior: reduce ? "auto" : "smooth" });
    });
  }

  var starBox = document.querySelector("[data-stars]");
  var starValue = document.querySelector("[data-stars-value]");
  if (starBox && starValue && window.fetch) {
    fetch("https://api.github.com/repos/harilvfs/npltz-android", {
      headers: { Accept: "application/vnd.github+json" },
      cache: "no-store",
    })
      .then(function (res) {
        return res.ok ? res.json() : null;
      })
      .then(function (data) {
        var count = data && data.stargazers_count;
        if (!count) return;
        starValue.textContent =
          count >= 1000 ? (count / 1000).toFixed(1).replace(".0", "") + "k" : String(count);
        starBox.hidden = false;
      })
      .catch(function () {});
  }

  /* ------------------------------------------------ copy code */

  function copyText(text) {
    if (navigator.clipboard && window.isSecureContext) {
      return navigator.clipboard.writeText(text);
    }
    return new Promise(function (resolve, reject) {
      var area = document.createElement("textarea");
      area.value = text;
      area.setAttribute("readonly", "");
      area.style.cssText = "position:fixed;left:-9999px;top:0";
      document.body.appendChild(area);
      area.select();
      var ok = false;
      try {
        ok = document.execCommand("copy");
      } catch (e) {}
      area.remove();
      if (ok) resolve();
      else reject(new Error("copy failed"));
    });
  }

  document.addEventListener("click", function (event) {
    var button = event.target.closest(".copy-btn");
    if (!button) return;
    var block = button.closest(".code-block");
    var code = block ? block.querySelector("code") : null;
    if (!code) return;
    var use = button.querySelector("use");
    var label = button.getAttribute("aria-label") || "Copy";
    var lines = Array.prototype.slice.call(code.querySelectorAll(".cmd-line"));
    var text = lines.length
      ? lines.map(function (line) { return line.textContent.trim(); }).join("\n")
      : code.textContent.trim();
    copyText(text)
      .then(function () {
        button.classList.add("copied");
        if (use) use.setAttribute("href", "#i-check");
        button.setAttribute("aria-label", "Copied");
        button.title = "Copied";
        clearTimeout(button.copyTimer);
        button.copyTimer = window.setTimeout(function () {
          button.classList.remove("copied");
          if (use) use.setAttribute("href", "#i-copy");
          button.setAttribute("aria-label", label);
          button.title = "Copy";
        }, 1800);
      })
      .catch(function () {});
  });

  var rail = document.querySelector(".rail");
  if (rail) {
    var drag = null;

    rail.addEventListener("pointerdown", function (e) {
      if (e.pointerType !== "mouse" || e.button !== 0) return;
      drag = { x: e.clientX, left: rail.scrollLeft };
      rail.classList.add("is-dragging");
      e.preventDefault();
    });

    window.addEventListener("pointermove", function (e) {
      if (!drag) return;
      rail.scrollLeft = drag.left - (e.clientX - drag.x);
    });

    window.addEventListener("pointerup", function () {
      if (!drag) return;
      drag = null;
      rail.classList.remove("is-dragging");
    });
  }
})();
