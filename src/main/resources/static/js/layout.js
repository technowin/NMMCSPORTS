async function updateHeaderAuth() {
    const logoutButton = document.getElementById("logout-button");
    if (!logoutButton) return;

    const response = await fetch("/api/auth/me");
    if (!response.ok) {
        throw new Error(`Failed to check login status: HTTP ${response.status}`);
    }

    const user = await response.json();
    const isLoggedIn = user.loggedIn === true;
    const roleId = Number(user.roleId);

    document.querySelectorAll(".role-menu").forEach((menu) => {
        const menuRole = Number(menu.dataset.role);

        if (isLoggedIn && roleId === menuRole) {
            menu.hidden = false;
        } else {
            menu.hidden = true;
        }
    });    
    const profileAvatar = document.getElementById("header-profile-avatar");
    const profilePhoto = document.getElementById("header-profile-photo");
    const headerUsername = document.getElementById("header-username");
    document.querySelectorAll(".header-actions .auth-link").forEach((link) => {
        link.hidden = isLoggedIn;
    });
    logoutButton.hidden = !isLoggedIn;
    if (headerUsername) {
        headerUsername.textContent = user.username || "";
        headerUsername.hidden = !isLoggedIn || !user.username;
        headerUsername.title = user.username || "";
    }
    if (profileAvatar && profilePhoto) {
        const photoPath = typeof user.photoPath === "string" ? user.photoPath : "";
        profileAvatar.hidden = !isLoggedIn;
        profilePhoto.hidden = !isLoggedIn || !photoPath;
        profileAvatar.setAttribute(
            "aria-label",
            user.fullName ? `${user.fullName}'s profile picture` : "Profile picture"
        );
        if (isLoggedIn && photoPath) {
            const encodedPath = photoPath.split("/").map(encodeURIComponent).join("/");
            profilePhoto.src = `/api/files/${encodedPath}`;
            profilePhoto.onerror = () => {
                profilePhoto.hidden = true;
            };
        } else {
            profilePhoto.removeAttribute("src");
        }
    }
    document.querySelectorAll("[data-hide-when-authenticated]").forEach((element) => {
        element.hidden = isLoggedIn;
    });
}

async function logoutFromHeader() {
    const confirmed = window.Swal
        ? (await window.Swal.fire({
            title: "Logout?",
            text: "Are you sure you want to logout?",
            icon: "question",
            showCancelButton: true,
            confirmButtonText: "Yes, Logout",
            cancelButtonText: "Cancel",
            confirmButtonColor: "#0b3d7a"
        })).isConfirmed
        : window.confirm("Are you sure you want to logout?");
    if (!confirmed) return;

    try {
        const response = await fetch("/api/auth/logout", { method: "POST" });
        if (!response.ok) {
            throw new Error(`Logout failed: HTTP ${response.status}`);
        }
        const result = await response.json();
        if (result.success !== true) {
            throw new Error(result.message || "Logout failed.");
        }

        if (window.Swal) {
            await window.Swal.fire({
                icon: "success",
                title: "Logged Out",
                text: "Redirecting to home page...",
                timer: 1500,
                showConfirmButton: false
            });
        }
        window.location.href = "/index.html";
    } catch (error) {
        console.error("Could not log out.", error);
        if (window.Swal) {
            window.Swal.fire({
                icon: "error",
                title: "Error",
                text: "Could not logout. Try again."
            });
        } else {
            window.alert("Could not logout. Try again.");
        }
    }
}

document.addEventListener("click", (event) => {
    if (!(event.target instanceof Element)) return;

    if (event.target.closest("#language-toggle")) {
        const isEnglish = document.body.classList.toggle("english");
        document.documentElement.lang = isEnglish ? "en" : "mr";
        document.getElementById("language-toggle").setAttribute("aria-pressed", String(isEnglish));
    }

    if (event.target.closest("#back-to-top")) {
        window.scrollTo({ top: 0, behavior: "smooth" });
        return;
    }

    if (event.target.closest("#logout-button")) {
        void logoutFromHeader();
        return;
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

    try {
        await updateHeaderAuth();
    } catch (error) {
        console.error("Could not determine the current login state.", error);
    }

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
