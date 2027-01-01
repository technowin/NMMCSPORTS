const profileForm = document.getElementById("profile-form");
const profileMessage = document.getElementById("profile-message");
const saveProfileButton = document.getElementById("save-profile");

function setProfileMessage(message, state = "") {
    profileMessage.textContent = message;
    profileMessage.dataset.state = state;
}

async function loadProfile() {
    const response = await fetch("/api/auth/profile");
    const profile = await response.json();
    if (response.status === 401) {
        window.location.href = "/login";
        return;
    }
    if (!response.ok) {
        throw new Error(profile.message || `Could not load profile (HTTP ${response.status}).`);
    }

    const fields = [
        "id", "username", "firstName", "middleName", "lastName", "fullName",
        "email", "phone", "benefecieryName", "aadhar", "firstTimeLogin",
        "lastLogin", "isActive", "isStaff", "isSuperuser", "roleId",
        "emailVerified", "isLoggedIn", "lastActivity"
    ];
    fields.forEach((field) => {
        const input = document.getElementById(field);
        input.value = profile[field] == null ? "" : String(profile[field]);
    });
}

profileForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!profileForm.reportValidity()) return;

    saveProfileButton.disabled = true;
    Swal.fire({
        title: "Saving profile...",
        allowOutsideClick: false,
        didOpen: () => Swal.showLoading()
    });
    try {
        const payload = Object.fromEntries(
            ["firstName", "middleName", "lastName", "fullName", "email", "phone", "benefecieryName"]
                .map((field) => [field, document.getElementById(field).value])
        );
        const response = await fetch("/api/auth/profile", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const result = await response.json();
        if (response.status === 401) {
            Swal.close();
            window.location.href = "/login";
            return;
        }
        if (!response.ok || result.success !== true) {
            throw new Error(result.message || `Could not save profile (HTTP ${response.status}).`);
        }

        await Swal.fire("Success!", result.message, "success");
        window.location.href = "/dashboard";
    } catch (error) {
        console.error("Could not save profile.", error);
        const message = error.message || "Could not save your profile. Please try again.";
        setProfileMessage(message, "error");
        await Swal.fire("Error", message, "error");
    } finally {
        saveProfileButton.disabled = false;
    }
});

loadProfile().catch((error) => {
    console.error("Could not load profile.", error);
    setProfileMessage(error.message || "Could not load your profile. Please try again.", "error");
});
