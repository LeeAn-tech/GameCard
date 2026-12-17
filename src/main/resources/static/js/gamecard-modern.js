document.addEventListener("DOMContentLoaded", () => {
    initScrollReveal();
    initAjaxCartButtons();
    initTiltCards();
});

function getCsrfHeaders() {
    const tokenMeta = document.querySelector('meta[name="_csrf"]');
    const headerMeta = document.querySelector('meta[name="_csrf_header"]');
    const headers = {};
    if (tokenMeta && headerMeta) {
        headers[headerMeta.content] = tokenMeta.content;
    }
    return headers;
}

function showToast(message, isError = false) {
    let stack = document.getElementById("gc-toast-stack");
    if (!stack) {
        stack = document.createElement("div");
        stack.id = "gc-toast-stack";
        stack.className = "gc-toast-stack";
        document.body.appendChild(stack);
    }
    const toast = document.createElement("div");
    toast.className = "gc-toast" + (isError ? " error" : "");
    toast.innerHTML = `<i class="fa-solid ${isError ? "fa-circle-exclamation text-danger" : "fa-circle-check text-info"}"></i><span>${message}</span>`;
    stack.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = "0";
        toast.style.transform = "translateY(10px)";
        setTimeout(() => toast.remove(), 250);
    }, 3200);
}

function initAjaxCartButtons() {
    document.querySelectorAll(".js-add-cart").forEach((btn) => {
        btn.addEventListener("click", async (e) => {
            e.preventDefault();
            const productId = btn.dataset.productId;
            const qtyInput = document.getElementById("detail-qty");
            const quantity = qtyInput ? parseInt(qtyInput.value || "1", 10) : 1;

            try {
                const body = new URLSearchParams({ id: productId, quantity: String(quantity) });
                const resp = await fetch("/cart/api/add", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded",
                        ...getCsrfHeaders()
                    },
                    body
                });

                if (resp.redirected || resp.status === 401 || resp.status === 403) {
                    window.location.href = "/auth/login";
                    return;
                }

                const data = await resp.json();
                if (data.ok) {
                    const badge = document.getElementById("gc-cart-badge");
                    if (badge) {
                        badge.textContent = data.cartCount;
                        badge.classList.remove("bump");
                        void badge.offsetWidth;
                        badge.classList.add("bump");
                    }
                    showToast(data.message);
                } else {
                    showToast(data.message || "Không thể thêm vào giỏ hàng", true);
                }
            } catch (err) {
                window.location.href = "/auth/login";
            }
        });
    });
}

function togglePinReveal(btn) {
    const targetId = btn.dataset.target;
    const el = document.getElementById(targetId);
    if (!el) return;
    const revealed = el.classList.toggle("revealed");
    btn.innerHTML = revealed
        ? '<i class="fa-solid fa-eye-slash"></i> Ẩn'
        : '<i class="fa-solid fa-eye"></i> Hiện PIN';
}

function copyCodeValue(text, label = "mã") {
    if (!text) return;
    navigator.clipboard.writeText(text).then(() => {
        showToast("Đã sao chép " + label + " vào clipboard!");
    }).catch(() => {
        showToast("Không thể sao chép tự động, vui lòng bôi đen để copy.", true);
    });
}

function initScrollReveal() {
    const items = document.querySelectorAll(".gc-reveal");
    if (!items.length) return;
    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry, idx) => {
            if (entry.isIntersecting) {
                setTimeout(() => entry.target.classList.add("visible"), idx * 45);
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.08 });
    items.forEach((item) => observer.observe(item));
}

function initTiltCards() {
    document.querySelectorAll(".gc-tilt").forEach((card) => {
        card.addEventListener("mousemove", (e) => {
            const rect = card.getBoundingClientRect();
            const x = (e.clientX - rect.left) / rect.width - 0.5;
            const y = (e.clientY - rect.top) / rect.height - 0.5;
            card.style.transform = `perspective(700px) rotateX(${(-y * 5).toFixed(2)}deg) rotateY(${(x * 5).toFixed(2)}deg) translateY(-6px)`;
        });
        card.addEventListener("mouseleave", () => {
            card.style.transform = "";
        });
    });
}
