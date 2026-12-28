document.addEventListener("click", (event) => {
    if (!(event.target instanceof Element)) return;

    if (event.target.closest("#language-toggle")) {
        const isEnglish = document.body.classList.toggle("english");
        document.documentElement.lang = isEnglish ? "en" : "mr";
        document.getElementById("language-toggle").setAttribute("aria-pressed", String(isEnglish));
    }

    const menuToggle = event.target.closest("#menu-toggle");
    const siteNav = document.getElementById("site-nav");
    if (menuToggle && siteNav) {
        const isOpen = siteNav.classList.toggle("open");
        menuToggle.setAttribute("aria-expanded", String(isOpen));
    } else if (event.target.closest("#site-nav a") && siteNav) {
        siteNav.classList.remove("open");
        document.getElementById("menu-toggle").setAttribute("aria-expanded", "false");
    }
});

async function loadFragments() {
    const hosts = [...document.querySelectorAll("[data-include]")];
    await Promise.all(hosts.map(async (host) => {
        const path = host.dataset.include;
        const response = await fetch(path);
        if (!response.ok) {
            throw new Error(`Failed to load ${path}: HTTP ${response.status}`);
        }
        host.innerHTML = await response.text();
    }));

    const year = document.getElementById("year");
    if (year) year.textContent = new Date().getFullYear();
}

loadFragments().catch((error) => {
    console.error("Could not load shared page fragments.", error);
    document.querySelectorAll("[data-include]").forEach((host) => {
        if (!host.hasChildNodes()) {
            host.setAttribute("role", "alert");
            host.textContent = "A shared page section could not be loaded.";
        }
    });
});
