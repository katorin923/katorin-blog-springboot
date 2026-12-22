(() => {
    function buildToc() {
        const body = document.getElementById("articleBody");
        const toc = document.getElementById("articleToc");
        if (!body || !toc) return;

        const headings = body.querySelectorAll("h2, h3");
        if (!headings.length) return;

        const frag = document.createDocumentFragment();

        headings.forEach((h, index) => {
            if (!h.id) h.id = `sec-${index + 1}`;

            const li = document.createElement("li");
            const a = document.createElement("a");
            a.className = "sidebar-toc-link";
            if (h.tagName.toLowerCase() === "h3") a.style.paddingLeft = "18px";
            a.href = `#${h.id}`;
            a.textContent = h.textContent || `Section ${index + 1}`;
            li.appendChild(a);
            frag.appendChild(li);
        });

        toc.replaceChildren(frag);
    }

    function initTocActive() {
        const headings = document.querySelectorAll("#articleBody h2, #articleBody h3");
        const links = document.querySelectorAll(".sidebar-toc-link");
        if (!headings.length || !links.length || !("IntersectionObserver" in window)) return;

        const observer = new IntersectionObserver((entries) => {
            entries.forEach((entry) => {
                if (!entry.isIntersecting) return;
                links.forEach((l) => l.classList.remove("active"));
                const active = document.querySelector(`.sidebar-toc-link[href="#${entry.target.id}"]`);
                if (active) active.classList.add("active");
            });
        }, { rootMargin: "-20% 0px -70% 0px" });

        headings.forEach((h) => observer.observe(h));
    }

    function run() {
        buildToc();
        initTocActive();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", run);
    } else {
        run();
    }
})();
