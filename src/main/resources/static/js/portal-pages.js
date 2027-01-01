const sports = [
    ["Archery", "🏹", "14, 17, 19 · Boys & Girls"],
    ["Athletics", "🏃", "14, 17, 19 · Boys & Girls"],
    ["Badminton", "🏸", "14, 17, 19 · Boys & Girls"],
    ["Ball Badminton", "🏸", "14, 17, 19 · Boys & Girls"],
    ["Baseball", "⚾", "14, 17, 19 · Boys & Girls"],
    ["Basketball", "🏀", "14, 17, 19 · Boys & Girls"],
    ["Boxing", "🥊", "14 · Boys; 17, 19 · Boys & Girls"],
    ["Carrom", "🎯", "14, 17, 19 · Boys & Girls"],
    ["Chess", "♟️", "14, 17, 19 · Boys & Girls"],
    ["Cricket", "🏏", "14 · Boys; 17, 19 · Boys & Girls"],
    ["Cycling (Road Race)", "🚴", "14, 17, 19 · Boys & Girls", "Track direct selection trial"],
    ["Dodgeball", "🤾", "17, 19 · Boys & Girls"],
    ["Fencing", "🤺", "14, 17, 19 · Boys & Girls"],
    ["Football", "⚽", "14, 17, 19 · Boys & Girls"],
    ["Gymnastics", "🤸", "14, 17, 19 · Boys & Girls"],
    ["Handball", "🤾", "14, 17, 19 · Boys & Girls"],
    ["Hockey", "🏑", "14, 17, 19 · Boys & Girls"],
    ["Judo", "🥋", "14, 17, 19 · Boys & Girls"],
    ["Kabaddi", "🤼", "14, 17, 19 · Boys & Girls"],
    ["Karate", "🥋", "14, 17, 19 · Boys & Girls"],
    ["Kho-Kho", "🏃", "14, 17, 19 · Boys & Girls"],
    ["Kickboxing", "🥊", "14, 17, 19 · Boys & Girls"],
    ["Lawn Tennis", "🎾", "14, 17, 19 · Boys & Girls"],
    ["Mallakhamb", "🤸", "14, 17, 19 · Boys & Girls"],
    ["Nehru Hockey", "🏑", "15, 17 · Boys & Girls"],
    ["Netball", "🏐", "14, 17, 19 · Boys & Girls"],
    ["Rifle Shooting", "🎯", "14, 17, 19 · Boys & Girls"],
    ["Rollerball", "🛼", "14, 17, 19 · Boys & Girls"],
    ["Roller Skating", "⛸️", "11, 14, 17, 19 · Boys & Girls", "Roller Hockey: 19 · Boys"],
    ["Shootingball", "🏐", "17, 19 · Boys & Girls"],
    ["Sikai Martial Art", "🥋", "14, 17, 19 · Boys & Girls"],
    ["Softball", "🥎", "14, 17, 19 · Boys & Girls"],
    ["Squash", "🎾", "14, 17, 19 · Boys & Girls"],
    ["Subroto Mukherjee Football", "⚽", "14 · Boys; 17 · Boys"],
    ["Swimming & Diving", "🏊", "14, 17, 19 · Boys & Girls"],
    ["Table Tennis", "🏓", "14, 17, 19 · Boys & Girls"],
    ["Taekwondo", "🥋", "14, 17, 19 · Boys & Girls"],
    ["Throwball", "🏐", "14, 17, 19 · Boys & Girls"],
    ["Volleyball", "🏐", "14, 17, 19 · Boys & Girls"],
    ["Weightlifting", "🏋️", "17, 19 · Boys & Girls"],
    ["Wrestling Freestyle", "🤼", "14, 17, 19 · Boys & Girls", "Wrestling Greco-Roman: 17, 19 · Boys"],
    ["Wushu", "🥋", "17, 19 · Boys & Girls"],
    ["Yogasana", "🧘", "14, 17, 19 · Boys & Girls"],
    ["Rugby", "🏉", "14, 17, 19 · Boys & Girls"],
    ["Modern Pentathlon", "🏅", "17, 19 · Boys & Girls"],
    ["Sepak Takraw", "⚽", "14, 17, 19 · Boys & Girls"],
    ["Soft Tennis", "🎾", "14, 17, 19 · Boys & Girls"],
    ["Teniquoit", "🥏", "14, 17, 19 · Boys & Girls"],
    ["Atya-Patya", "🏃", "14, 17, 19 · Boys & Girls"]
];

const scholarshipLevels = {
    international: {
        icon: "🥇", color: "#6d44e0", labelMr: "आंतरराष्ट्रीय स्तर", labelEn: "International Level",
        titleMr: "आंतरराष्ट्रीय स्तर क्रीडा शिष्यवृत्ती सहाय्य", titleEn: "International Level Sports Scholarship Assistance",
        descriptionMr: "आंतरराष्ट्रीय स्पर्धांमध्ये यश मिळवणाऱ्या खेळाडूंना वार्षिक क्रीडा शिष्यवृत्ती.",
        descriptionEn: "Annual sports scholarship for athletes achieving success in international competitions.",
        amounts: [37500, 25000, 18750, 12500]
    },
    national: {
        icon: "🏅", color: "#2172cd", labelMr: "राष्ट्रीय स्तर", labelEn: "National Level",
        titleMr: "राष्ट्रीय स्तर क्रीडा शिष्यवृत्ती सहाय्य", titleEn: "National Level Sports Scholarship Assistance",
        descriptionMr: "राष्ट्रीय स्पर्धांमध्ये यश मिळवणाऱ्या खेळाडूंना वार्षिक क्रीडा शिष्यवृत्ती.",
        descriptionEn: "Annual sports scholarship for athletes achieving success in national competitions.",
        amounts: [12500, 8750, 6250, 5000]
    },
    state: {
        icon: "🏆", color: "#0b805e", labelMr: "राज्य स्तर", labelEn: "State Level",
        titleMr: "राज्य स्तर क्रीडा शिष्यवृत्ती सहाय्य", titleEn: "State Level Sports Scholarship Assistance",
        descriptionMr: "राज्यस्तरीय स्पर्धांमध्ये यश मिळवणाऱ्या खेळाडूंना वार्षिक क्रीडा शिष्यवृत्ती.",
        descriptionEn: "Annual sports scholarship for athletes achieving success in state level competitions.",
        amounts: [6250, 5000, 3750]
    },
    district: {
        icon: "🎯", color: "#b83270", labelMr: "जिल्हा स्तर", labelEn: "District Level",
        titleMr: "जिल्हा स्तर क्रीडा शिष्यवृत्ती सहाय्य", titleEn: "District Level Sports Scholarship Assistance",
        descriptionMr: "जिल्हास्तरीय स्पर्धांमध्ये यश मिळवणाऱ्या खेळाडूंना वार्षिक क्रीडा शिष्यवृत्ती.",
        descriptionEn: "Annual sports scholarship for athletes achieving success in district level competitions.",
        amounts: [3750, 2500, 1250]
    }
};

const ranking = [
    ["प्रथम क्र.", "1st Place", "1"],
    ["द्वितीय क्र.", "2nd Place", "2"],
    ["तृतीय क्र.", "3rd Place", "3"],
    ["सहभाग", "Participation", "★"]
];

const requiredDocuments = [
    ["आधारकार्ड ची मूळ प्रत", "Original copy of Aadhaar card"],
    ["नवी मुंबई महानगरपालिका कार्यक्षेत्रामधील वास्तव्य असल्याचा पुरावा", "Proof of residence within the NMMC area"],
    ["जिल्हा / राज्य संघटना हमीपत्र", "District / State Association guarantee letter (Hamipatra)"]
];

const schemeTerms = [
    "सदरची क्रीडा शिष्यवृत्ती ही भारतीय ऑलिम्पिक / पॅरा ऑलिम्पिक समितीची मान्यता असलेल्या अथवा स्पोर्ट्स अथॉरिटी ऑफ इंडिया (स्पोर्ट्स मिनिस्ट्री) यांची मान्यता असलेले खेळ प्रकारांकरीताच लागू राहील.",
    "सदरची क्रीडा शिष्यवृत्ती ही महाराष्ट्र शासन क्रीडा व युवकसेवा संचालनालयामार्फत आयोजित करण्यात येत असलेल्या मान्यताप्राप्त खेळांच्या शालेय क्रीडा स्पर्धेमध्ये प्राविण्य प्राप्त खेळाडूकरीता लागू असेल.",
    "त्याचबरोबर शाशन मान्यताप्राप्त अधिकृत खेळाच्या अससोसिएशन /संघटनेद्वारे आयोजित करण्यात आलेल्या जिल्हा /राज्य /राष्ट्रीय अजिंक्यपद निवड चाचणी स्पर्धेत सहभागी होऊन प्राविण्य (प्रथम /द्वितीय /तृतीय ) प्राप्त केलेल्या खेळाडूकरिता क्रीडा शिष्यवृत्ती लागू राहील.",
    "जिल्हास्तरीय व राज्यस्तरीय स्पर्धा सहभागी झालेल्या खेळाडूस [...] वर्षामध्ये जिल्हास्तरीय किंवा राज्यस्तरीय यापैकी देय असलेल्या रकमेचा अधिकची जी रक्कम असेल ती रक्कम क्रीडा शिष्यवृत्ती म्हणून त्याच्या वर्षाकरीता एकदाच देय राहील. देण्यात येणारा ट्रॅक सूट/ब्लेझर, अपर जॅकेट, लोअर (पॅन्ट) व टी-शर्ट महापालिका लोगोसह प्रिंट ही बाब राहील.",
    "सादर करण्यात येणारे प्राविण्य प्रमाणपत्र संबंधित असोसिएशनकडून परिशिष्ट \"अ\" मधील विहित नमुन्यात प्रमाणित करून योग्य कागदपत्रे सादर करणे बंधनकारक राहील.",
    "सदरची क्रीडा शिष्यवृत्ती ही नवी मुंबई महानगरपालिका कार्यक्षेत्रातील किमान 05 वर्षे रहिवासी खेळाडूस देय राहील. त्यासाठी पुरावा म्हणून आधार कार्ड/शिधापत्रिका/स्थानिक संस्था [...] नगरसेवक/नगरसेविकाचे शिफारसपत्र सादर करणे आवश्यक राहील.",
    "एखाद्या खाजगी/वैयक्तिक/संस्थेकडून आयोजित/निर्मित केलेल्या स्वरूपाच्या स्पर्धामध्ये [...] भाग घेऊन मिळविलेल्या प्राविण्य प्रमाणपत्रांचा विचार करण्यात येणार नाही.",
    "अर्ज हा मुदतीमध्ये सादर करणे आवश्यक राहील. अर्जामध्ये दिलेली माहिती खोटी/चुकीची अथवा दिशाभूल करणारी आढळल्यास सादर केलेली शिष्यवृत्ती भविष्यात कोणत्याही योजनेच्या लाभासाठी अपात्र राहील व दिली असल्यास ती वसूल केली जाईल.",
    "क्रीडा शिष्यवृत्ती निवडीस खेळाडूस व अनुदान मिळण्यास अर्जदारास हक्क सांगता येणार नाही.",
    "क्रीडा शिष्यवृत्ती अर्ज हे खेळाडूंना निशुल्क देण्यात येतील.",
    "उपरोक्त प्रस्तावित क्रीडा शिष्यवृत्तीकरीता वार्षिक खर्च क्रीडा व सांस्कृतिक विभागाकडील \"क्रीडा शिष्यवृत्ती/खेळाडूंना आर्थिक सहाय्य\" या लेखाशिर्षाखालील तरतूद रक्कम रु. 50.00 लक्ष मधून भागविता येईल व या पुढेही याच लेखाशिर्षातील त्या त्या वर्षातील तरतूद रकमेएवढ्या सदरचा खर्च भागविण्यात येईल."
];

function bilingual(mr, en) {
    return `<span class="mr">${mr}</span><span class="en">${en}</span>`;
}

function renderSportsMarquee() {
    const marquee = document.querySelector("[data-sports-marquee] .sports-marquee-track");
    if (!marquee) return;
    const cards = sports.map(([name, icon]) =>
        `<div class="sports-marquee-item"><span aria-hidden="true">${icon}</span>${name}</div>`
    ).join("");
    marquee.innerHTML = `<div class="sports-marquee-group">${cards}</div><div class="sports-marquee-group" aria-hidden="true">${cards}</div>`;
}

function renderSchemes(host) {
    const items = Object.entries(scholarshipLevels).map(([level, scheme], index) => `
        <article class="scheme-list-card" data-level="${level}">
            <div class="scheme-list-badge"><span aria-hidden="true">${scheme.icon}</span><strong>0${index + 1} · ${scheme.labelEn}</strong></div>
            <div class="scheme-list-copy">
                <h2>${bilingual(scheme.titleMr, scheme.titleEn)}</h2>
                <p>${bilingual(scheme.descriptionMr, scheme.descriptionEn)}</p>
                <div class="scheme-list-perks"><span>${bilingual("प्रथम / द्वितीय / तृतीय", "1st / 2nd / 3rd Place")}</span><span>${bilingual("स्पर्धा आर्थिक सहाय्य", "Competition financial aid")}</span><span>${bilingual("ट्रॅकसूट सोबत", "Tracksuit included")}</span></div>
            </div>
            <div class="scheme-list-actions">
                <a class="button button-primary" href="/scheme-details.html?level=${level}">${bilingual("अधिक माहिती", "View Details")}</a>
                <a class="button button-outline" href="/login">${bilingual("अर्ज करा", "Apply Now")}</a>
            </div>
        </article>`).join("");
    host.innerHTML = `
        <section class="portal-hero"><div class="wrap">
            <nav class="portal-breadcrumb"><a href="/">${bilingual("मुख्यपृष्ठ", "Home")}</a> / ${bilingual("योजना", "Schemes")}</nav>
            <h1>${bilingual("क्रीडा शिष्यवृत्ती योजना", "Sports Scholarship Schemes")}</h1>
            <p>${bilingual("यशाच्या पायरीनुसार चार स्तरांवरील क्रीडा शिष्यवृत्ती योजना शोधा आणि ऑनलाइन अर्ज करा.", "Explore four levels of sports scholarships, matched to the step of success you have reached, and apply online.")}</p>
        </div></section>
        <section class="portal-content"><div class="wrap">
            <div class="scheme-list">${items}</div>
            <aside class="eligibility-band">
                <div><h2>${bilingual("पात्रता कालावधी", "Eligibility Period")}</h2><p>${bilingual("१ एप्रिल २०२५ ते ३१ मार्च २०२६ दरम्यान स्पर्धांमध्ये सहभागी झालेले खेळाडू पात्र आहेत.", "Athletes who competed between 1 April 2025 and 31 March 2026 are eligible.")}</p></div>
                <div class="eligibility-dates"><div class="eligibility-date"><strong>1</strong>${bilingual("एप्रिल 2025", "Apr 2025")}</div><i></i><div class="eligibility-date"><strong>31</strong>${bilingual("मार्च 2026", "Mar 2026")}</div></div>
            </aside>
        </div></section>`;
}

function renderSports(host) {
    const rows = sports.map(([name, , age, subtype], index) => `
        <tr data-search="${`${name} ${age} ${subtype || ""}`.toLowerCase()}">
            <td>${index + 1}</td><td><strong>${name}</strong>${subtype ? `<span class="sport-subtype">↳ ${subtype}</span>` : ""}</td><td><span class="age-chip">${age}</span></td>
        </tr>`).join("");
    host.innerHTML = `
        <section class="portal-hero"><div class="wrap">
            <nav class="portal-breadcrumb"><a href="/">${bilingual("मुख्यपृष्ठ", "Home")}</a> / ${bilingual("खेळ", "Sports")}</nav>
            <h1>${bilingual("खेळ प्रकार", "Sports")}</h1>
            <p>${bilingual("महानगरपालिकेमार्फत मान्यताप्राप्त ४९ खेळ प्रकार व त्यांचे वयोगट.", "49 recognised sports and their age groups.")}</p>
        </div></section>
        <section class="portal-content"><div class="wrap">
            <div class="sports-toolbar"><label class="sr-only" for="sport-search">Search sports</label><input class="sports-search" id="sport-search" type="search" placeholder="खेळ शोधा / Search sport"><span class="sports-count" id="sports-count" aria-live="polite">49 sports</span></div>
            <div class="sports-table-wrap"><table class="sports-table"><thead><tr><th>No.</th><th>${bilingual("खेळ", "Sport")}</th><th>${bilingual("वयोगट", "Age group")}</th></tr></thead><tbody id="sports-rows">${rows}</tbody></table><p class="no-sports" id="no-sports" hidden>${bilingual("खेळ आढळले नाहीत.", "No sports found.")}</p></div>
        </div></section>`;
    const search = host.querySelector("#sport-search");
    const sportRows = [...host.querySelectorAll("#sports-rows tr")];
    const count = host.querySelector("#sports-count");
    search.addEventListener("input", () => {
        const query = search.value.trim().toLowerCase();
        let visible = 0;
        sportRows.forEach((row) => {
            row.hidden = !row.dataset.search.includes(query);
            if (!row.hidden) visible++;
        });
        count.textContent = `${visible} ${visible === 1 ? "sport" : "sports"}`;
        host.querySelector("#no-sports").hidden = visible > 0;
    });
}

function renderAbout(host) {
    const offerCards = Object.entries(scholarshipLevels).reverse().map(([level, scheme]) => `
        <article class="about-offer-card" data-level="${level}">
            <span aria-hidden="true">${scheme.icon}</span>
            <h3>${bilingual(scheme.labelMr, scheme.labelEn)}</h3>
            <p>${bilingual(scheme.descriptionMr, scheme.descriptionEn)}</p>
            <a href="/scheme-details.html?level=${level}">${bilingual("योजना पहा →", "View schemes →")}</a>
        </article>`).join("");
    host.innerHTML = `
        <section class="about-hero"><div class="wrap about-hero-grid">
            <div class="about-hero-copy">
                <nav class="portal-breadcrumb"><a href="/">${bilingual("मुख्यपृष्ठ", "Home")}</a> / ${bilingual("आमच्याबद्दल", "About Us")}</nav>
                <span class="portal-eyebrow">${bilingual("नवी मुंबई महानगरपालिका · क्रीडा विभाग", "Navi Mumbai Municipal Corporation · Sports Department")}</span>
                <h1>${bilingual("आमच्याबद्दल", "About Us")}</h1>
                <p>${bilingual("नवी मुंबई महानगरपालिकेचा क्रीडा विभाग शहरातील खेळाडूंच्या पाठीशी उभा आहे. खेळाडूंना आर्थिक सहाय्य, प्रोत्साहन आणि संधी उपलब्ध करून देणे हे आमचे ध्येय आहे.", "The Sports Department of Navi Mumbai Municipal Corporation stands behind the city's athletes, offering support, encouragement and opportunity.")}</p>
                <div class="about-hero-actions"><a class="button button-primary" href="/schemes.html">${bilingual("योजना पहा", "View Schemes")}</a><a class="button button-outline" href="/login">${bilingual("लॉगिन", "Login")}</a></div>
            </div>
            <div class="about-building-photo" role="img" aria-label="Navi Mumbai Municipal Corporation building">
                <span>${bilingual("४ स्तरांवर शिष्यवृत्ती", "Scholarships at 4 levels")}</span>
            </div>
        </div></section>
        <section class="portal-content"><div class="wrap">
            <div class="mission-grid">
                <article class="mission-card"><span aria-hidden="true">🎯</span><h2>${bilingual("आमचे ध्येय", "Our Mission")}</h2><p>${bilingual("नवी मुंबईतील प्रत्येक गुणवान खेळाडूला योग्य वेळी आर्थिक पाठबळ आणि संधी मिळावी, यासाठी पारदर्शक व सुलभ व्यवस्था उभारणे.", "To build a transparent and simple system so that every talented athlete in Navi Mumbai receives timely financial support and opportunity.")}</p></article>
                <article class="mission-card"><span aria-hidden="true">🔭</span><h2>${bilingual("आमची दृष्टी", "Our Vision")}</h2><p>${bilingual("नवी मुंबईला खेळाडूंचे शहर बनवणे – जिथून राज्य, राष्ट्रीय आणि आंतरराष्ट्रीय स्तरावर चमकणारे खेळाडू घडतात.", "To make Navi Mumbai a city of athletes, producing champions who shine at state, national and international levels.")}</p></article>
            </div>
            <div class="about-section-heading"><h2 class="portal-section-title">${bilingual("आम्ही काय देतो", "What We Offer")}</h2><p>${bilingual("चार स्तरांवरील क्रीडा शिष्यवृत्ती अर्थसहाय्य – तुमच्या यशाच्या पायरीनुसार.", "Sports scholarship assistance at four levels, matched to the step of success you have reached.")}</p></div>
            <div class="about-offer-grid">${offerCards}</div>
            <h2 class="portal-section-title">${bilingual("योजनेची प्रक्रिया", "How It Works")}</h2>
            <ol class="about-steps">
                <li><span>1</span><h3>${bilingual("नोंदणी आणि लॉगिन", "Register &amp; Login")}</h3><p>${bilingual("पोर्टलवर खाते तयार करून लॉगिन करा.", "Create an account on the portal and log in.")}</p></li>
                <li><span>2</span><h3>${bilingual("अर्ज सादर करा", "Submit Application")}</h3><p>${bilingual("योजना निवडा, तपशील भरा आणि आवश्यक कागदपत्रे जोडा.", "Choose a scheme, fill in details and attach the required documents.")}</p></li>
                <li><span>3</span><h3>${bilingual("पडताळणी", "Verification")}</h3><p>${bilingual("क्रीडा विभाग अर्ज आणि कागदपत्रांची तपासणी करतो.", "The Sports Department checks the application and documents.")}</p></li>
                <li><span>4</span><h3>${bilingual("आर्थिक सहाय्य", "Financial Support")}</h3><p>${bilingual("मंजूर अर्जांना योजनेनुसार सहाय्य दिले जाते.", "Approved applications receive assistance as per the scheme.")}</p></li>
            </ol>
            <div class="about-cta"><div><h2>${bilingual("तुमचा प्रवास इथून सुरू होतो", "Your journey starts here")}</h2><p>${bilingual("योजना पहा आणि आजच ऑनलाइन अर्ज करा.", "Browse the schemes and apply online today.")}</p></div><div><a class="button button-primary" href="/schemes.html">${bilingual("योजना पहा", "View Schemes")}</a><a class="button button-outline" href="/">${bilingual("मुख्यपृष्ठ", "Home")}</a></div></div>
        </div></section>`;
}

function renderContact(host) {
    host.innerHTML = `
        <section class="portal-hero"><div class="wrap">
            <nav class="portal-breadcrumb"><a href="/">${bilingual("मुख्यपृष्ठ", "Home")}</a> / ${bilingual("संपर्क", "Contact")}</nav>
            <span class="portal-eyebrow">${bilingual("नवी मुंबई महानगरपालिका", "Navi Mumbai Municipal Corporation")}</span>
            <h1>${bilingual("संपर्क", "Contact Us")}</h1>
            <p>${bilingual("क्रीडा विभागाशी संपर्क साधा.", "Get in touch with the Sports Department.")}</p>
        </div></section>
        <section class="portal-content contact-content"><div class="wrap contact-page-grid">
            <div class="contact-info-card">
                <a class="contact-info-row" href="https://www.nmmc.gov.in" target="_blank" rel="noopener noreferrer"><span aria-hidden="true">☎</span><span>${bilingual("दूरध्वनी क्रमांकासाठी अधिकृत NMMC संकेतस्थळ पहा", "Check the official NMMC website for the current phone number")}</span></a>
                <a class="contact-info-row" href="mailto:info@nmmc.gov.in"><span aria-hidden="true">✉</span><span>info@nmmc.gov.in</span></a>
                <div class="contact-info-row"><span aria-hidden="true">📍</span><span>${bilingual("भूतळ, सेक्टर १५-अ, पाम बीच जंक्शन, सीबीडी बेलापूर, नवी मुंबई, महाराष्ट्र ४००६१४", "Ground Floor, Sector 15-A, Palm Beach Junction, CBD Belapur, Navi Mumbai, Maharashtra 400614")}</span></div>
                <a class="contact-info-row" href="https://www.nmmc.gov.in" target="_blank" rel="noopener noreferrer"><span aria-hidden="true">◷</span><span>${bilingual("कार्यालयीन वेळेसाठी अधिकृत NMMC संकेतस्थळ पहा", "Check the official NMMC website for current office hours")}</span></a>
            </div>
            <div class="contact-location-card">
                <span class="contact-location-pin" aria-hidden="true">📍</span>
                <h2>${bilingual("क्रीडा विभाग", "Sports Department")}</h2>
                <p>${bilingual("नवी मुंबई महानगरपालिका", "Navi Mumbai Municipal Corporation")}</p>
                <a class="button button-outline" href="https://www.nmmc.gov.in" target="_blank" rel="noopener noreferrer">${bilingual("अधिकृत संकेतस्थळ उघडा ↗", "Visit the official website ↗")}</a>
            </div>
        </div></section>`;
}

async function renderGallery(host) {
    host.innerHTML = `
        <section class="portal-hero"><div class="wrap">
            <nav class="portal-breadcrumb"><a href="/">${bilingual("मुख्यपृष्ठ", "Home")}</a> / ${bilingual("गॅलरी", "Gallery")}</nav>
            <span class="portal-eyebrow">${bilingual("क्रीडा विभाग", "Sports Department")}</span>
            <h1>${bilingual("फोटो गॅलरी", "Photo Gallery")}</h1>
            <p>${bilingual("नवी मुंबईतील क्रीडा उपक्रमांचे क्षण.", "Moments from sports activities across Navi Mumbai.")}</p>
        </div></section>
        <section class="portal-content"><div class="wrap">
            <p class="gallery-status" role="status">${bilingual("फोटो लोड होत आहेत...", "Loading photos...")}</p>
            <div class="gallery-grid"></div>
            <section class="gallery-empty" hidden>
                <h2>${bilingual("फोटो जोडण्याची पद्धत", "How to add photos")}</h2>
                <p>${bilingual("तुमचे फोटो src/main/resources/static/images/gallery/ या फोल्डरमध्ये ठेवा आणि खालील नमुन्याप्रमाणे src/main/resources/static/data/gallery.json मध्ये त्यांची नोंद करा.", "Put your photos in src/main/resources/static/images/gallery/ and list them in src/main/resources/static/data/gallery.json using the example below.")}</p>
                <pre><code>{
  "src": "/images/gallery/event-01.jpg",
  "alt": "Athletes at a sports event",
  "captionMr": "क्रीडा स्पर्धेतील क्षण",
  "captionEn": "A moment from a sports event"
}</code></pre>
            </section>
        </div></section>`;

    const status = host.querySelector(".gallery-status");
    const response = await fetch("/data/gallery.json");
    if (!response.ok) throw new Error(`Failed to load /data/gallery.json: HTTP ${response.status}`);
    const photos = await response.json();
    if (!Array.isArray(photos)) throw new TypeError("/data/gallery.json must contain an array of photos.");

    const grid = host.querySelector(".gallery-grid");
    if (photos.length === 0) {
        status.hidden = true;
        host.querySelector(".gallery-empty").hidden = false;
        return;
    }

    photos.forEach((photo, index) => {
        if (!photo || typeof photo.src !== "string" || !photo.src.startsWith("/images/gallery/")) {
            throw new TypeError(`Gallery photo ${index + 1} must use a path under /images/gallery/.`);
        }
        const figure = document.createElement("figure");
        figure.className = `gallery-item${index % 5 === 0 ? " gallery-item-wide" : ""}${index % 7 === 1 ? " gallery-item-tall" : ""}`;
        const link = document.createElement("a");
        link.className = "gallery-photo-link";
        link.href = photo.src;
        link.target = "_blank";
        link.rel = "noopener noreferrer";
        const image = document.createElement("img");
        image.src = photo.src;
        image.alt = photo.alt || photo.captionEn || "NMMC sports event";
        image.loading = "lazy";
        image.addEventListener("error", () => {
            console.error(`Could not load gallery photo: ${photo.src}`);
            figure.classList.add("gallery-image-error");
            link.remove();
            const unavailable = document.createElement("span");
            unavailable.textContent = `Photo not found: ${photo.src}`;
            figure.prepend(unavailable);
        }, { once: true });
        const caption = document.createElement("figcaption");
        const mr = document.createElement("span");
        mr.className = "mr";
        mr.textContent = photo.captionMr || "";
        const en = document.createElement("span");
        en.className = "en";
        en.textContent = photo.captionEn || "";
        caption.append(mr, en);
        link.append(image, caption);
        figure.append(link);
        grid.append(figure);
    });
    status.hidden = true;
}

function renderSchemeDetail(host) {
    const level = new URLSearchParams(window.location.search).get("level");
    const scheme = scholarshipLevels[level];
    if (!scheme) {
        host.innerHTML = `<section class="portal-content"><div class="wrap"><h1>${bilingual("योजना आढळली नाही", "Scheme not found")}</h1><a class="button button-primary" href="/schemes.html">${bilingual("सर्व योजना", "All Schemes")}</a></div></section>`;
        return;
    }
    const amounts = scheme.amounts.map((amount, index) => `
        <article class="award-card" style="--award-color:${scheme.color}">
            <span class="award-rank-number" aria-hidden="true">${ranking[index][2]}</span>
            <span class="award-place">${bilingual(ranking[index][0], ranking[index][1])}</span>
            <strong data-count-to="${amount}" aria-label="₹${amount.toLocaleString("en-IN")}">0</strong><small>/- ${bilingual("वार्षिक", "Annual")}</small>
            <span class="award-tracksuit">+ ${bilingual("ट्रॅकसूट", "Tracksuit")}</span>
        </article>`).join("");
    const documents = requiredDocuments.map(([mr, en], index) => `
        <li>${bilingual(mr, en)}${index === 2 ? `<a class="document-download" href="/downloads/Hamipatra_Format.docx" download>${bilingual("नमुना डाउनलोड करा", "Download Format")} · DOCX</a>` : ""}</li>`).join("");
    const terms = schemeTerms.map((term) => `<li>${term}</li>`).join("");

    host.innerHTML = `
        <section class="portal-hero detail-hero"><div class="wrap">
            <nav class="portal-breadcrumb"><a href="/">${bilingual("मुख्यपृष्ठ", "Home")}</a> / <a href="/schemes.html">${bilingual("योजना", "Schemes")}</a> / ${bilingual(scheme.labelMr, scheme.labelEn)}</nav>
            <span class="portal-eyebrow">${scheme.icon} ${bilingual(scheme.labelMr, scheme.labelEn)}</span>
            <h1>${bilingual(scheme.titleMr, scheme.titleEn)}</h1>
            <p>${bilingual(scheme.descriptionMr, scheme.descriptionEn)}</p>
        </div></section>
        <section class="portal-content"><div class="wrap detail-layout">
            <div class="detail-main">
                <h2 class="portal-section-title">${bilingual("लाभ", "Benefits")}</h2>
                <p class="detail-caption">${bilingual(`${scheme.labelMr} – वार्षिक क्रीडा शिष्यवृत्ती रक्कम`, `${scheme.labelEn} – Annual Sports Scholarship Amount`)}</p>
                <div class="award-grid ${scheme.amounts.length === 3 ? "three-awards" : ""}">${amounts}</div>
                <h2 class="portal-section-title">${bilingual("आवश्यक कागदपत्रे", "Required Documents")}</h2>
                <ul class="documents-list">${documents}</ul>
                <h2 class="portal-section-title">${bilingual("अटी व शर्ती", "Terms & Conditions")}</h2>
                <p class="terms-language-note en">The official notification terms are published in Marathi.</p>
                <ol class="terms-list">${terms}</ol>
            </div>
            <aside class="detail-aside">
                <section class="detail-box apply-box"><h2>${bilingual("अर्ज करा", "Apply Now")}</h2><p>${bilingual("ऑनलाइन अर्ज करण्यासाठी लॉगिन करा.", "Log in to submit your application online.")}</p><a class="button button-orange" href="/login">${bilingual("अर्ज करा", "Apply Now")}</a><a class="back-link" href="/schemes.html">← ${bilingual("सर्व योजना", "All Schemes")}</a></section>
                <section class="detail-box eligibility-box"><h2>${bilingual("पात्रता कालावधी", "Eligibility Period")}</h2>
                    <div class="detail-date-row"><div class="detail-date"><strong>1</strong>${bilingual("एप्रिल 2025", "Apr 2025")}</div><i class="detail-date-line"></i><div class="detail-date"><strong>31</strong>${bilingual("मार्च 2026", "Mar 2026")}</div></div>
                    <p class="eligibility-copy">${bilingual("या योजनेसाठी १ एप्रिल २०२५ ते ३१ मार्च २०२६ दरम्यान स्पर्धांमध्ये सहभागी झालेले खेळाडू पात्र आहेत.", "Athletes who competed in events between 1 April 2025 and 31 March 2026 are eligible for this scheme.")}</p>
                </section>
            </aside>
        </div></section>`;
    document.title = `${scheme.titleEn} | NMMC Sports`;
    animateAwardAmounts(host);
}

function animateAwardAmounts(host) {
    const counters = host.querySelectorAll("[data-count-to]");
    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    counters.forEach((counter) => {
        const target = Number(counter.dataset.countTo);
        if (reduceMotion) {
            counter.textContent = target.toLocaleString("en-IN");
            return;
        }

        const start = performance.now();
        const duration = 900;
        const update = (now) => {
            const progress = Math.min((now - start) / duration, 1);
            const easedProgress = 1 - Math.pow(1 - progress, 3);
            counter.textContent = Math.round(target * easedProgress).toLocaleString("en-IN");
            if (progress < 1) requestAnimationFrame(update);
        };
        requestAnimationFrame(update);
    });
}

renderSportsMarquee();
document.querySelectorAll("[data-page]").forEach((host) => {
    switch (host.dataset.page) {
        case "schemes": renderSchemes(host); break;
        case "sports": renderSports(host); break;
        case "about": renderAbout(host); break;
        case "contact": renderContact(host); break;
        case "gallery":
            void renderGallery(host).catch((error) => {
                console.error("Could not render the photo gallery.", error);
                const status = host.querySelector(".gallery-status");
                if (status) {
                    status.textContent = "Could not load the gallery. Check data/gallery.json and the image files.";
                    status.hidden = false;
                }
            });
            break;
        case "scheme-detail": renderSchemeDetail(host); break;
        default: console.error(`Unknown portal page type: ${host.dataset.page}`);
    }
});
