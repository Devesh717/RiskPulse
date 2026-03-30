const DEFAULT_CONFIG = {
    transactionBase: "http://localhost:8081",
    fraudBase: "http://localhost:8082",
    alertBase: "http://localhost:8083",
    analyticsBase: "http://localhost:8084"
};

const STORAGE_KEY = "riskpulse.frontend.config";

const elements = {
    configForm: document.querySelector("#configForm"),
    refreshAnalytics: document.querySelector("#refreshAnalytics"),
    serviceList: document.querySelector("#serviceList"),
    serviceHealthDot: document.querySelector("#serviceHealthDot"),
    transactionForm: document.querySelector("#transactionForm"),
    lookupForm: document.querySelector("#lookupForm"),
    fraudForm: document.querySelector("#fraudForm"),
    alertForm: document.querySelector("#alertForm"),
    transactionResult: document.querySelector("#transactionResult"),
    lookupResult: document.querySelector("#lookupResult"),
    fraudResult: document.querySelector("#fraudResult"),
    alertResult: document.querySelector("#alertResult"),
    totalTransactions: document.querySelector("#totalTransactions"),
    totalAmount: document.querySelector("#totalAmount"),
    successCount: document.querySelector("#successCount"),
    failedCount: document.querySelector("#failedCount"),
    flaggedCount: document.querySelector("#flaggedCount"),
    fraudRate: document.querySelector("#fraudRate"),
    dailyChart: document.querySelector("#dailyChart"),
    dailySummary: document.querySelector("#dailySummary"),
    kvTemplate: document.querySelector("#kvTemplate")
};

let config = loadConfig();

bindConfigForm();
bindButtons();
bindForms();
hydrateConfigInputs();
renderServiceCards();
loadAnalytics();
checkServices();

function loadConfig() {
    try {
        const saved = JSON.parse(localStorage.getItem(STORAGE_KEY));
        return { ...DEFAULT_CONFIG, ...(saved || {}) };
    } catch (error) {
        return { ...DEFAULT_CONFIG };
    }
}

function saveConfig(nextConfig) {
    config = nextConfig;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(nextConfig));
    renderServiceCards();
    checkServices();
    loadAnalytics();
}

function bindConfigForm() {
    elements.configForm.addEventListener("submit", (event) => {
        event.preventDefault();
        const formData = new FormData(event.currentTarget);
        saveConfig({
            transactionBase: normalizeBaseUrl(formData.get("transactionBase")),
            fraudBase: normalizeBaseUrl(formData.get("fraudBase")),
            alertBase: normalizeBaseUrl(formData.get("alertBase")),
            analyticsBase: normalizeBaseUrl(formData.get("analyticsBase"))
        });
    });
}

function bindButtons() {
    document.querySelectorAll("[data-scroll-target]").forEach((button) => {
        button.addEventListener("click", () => {
            const target = document.querySelector(button.dataset.scrollTarget);
            target?.scrollIntoView({ behavior: "smooth", block: "start" });
        });
    });

    elements.refreshAnalytics.addEventListener("click", () => {
        loadAnalytics();
        checkServices();
    });
}

function bindForms() {
    elements.transactionForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        setLoading(elements.transactionResult, "Submitting transaction...");

        const formData = new FormData(event.currentTarget);
        const payload = {
            transactionRef: formData.get("transactionRef"),
            userId: Number(formData.get("userId")),
            amount: Number(formData.get("amount"))
        };

        await handleRequest({
            url: `${config.transactionBase}/api/transaction-service`,
            method: "POST",
            payload,
            container: elements.transactionResult,
            transform: (data) => ({
                "Transaction ID": data.id,
                Reference: data.transactionRef,
                Status: data.status,
                Message: data.message
            })
        });
    });

    elements.lookupForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        setLoading(elements.lookupResult, "Fetching transaction...");

        const formData = new FormData(event.currentTarget);
        const transactionId = Number(formData.get("transactionId"));

        await handleRequest({
            url: `${config.transactionBase}/api/transaction-service/${transactionId}`,
            method: "GET",
            container: elements.lookupResult,
            transform: (data) => ({
                "Transaction ID": data.id,
                Reference: data.transactionRef,
                Status: data.status,
                Message: data.message
            })
        });
    });

    elements.fraudForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        setLoading(elements.fraudResult, "Running fraud evaluation...");

        const formData = new FormData(event.currentTarget);
        const activeHours = String(formData.get("userActiveHours") || "");
        const payload = {
            userId: Number(formData.get("userId")),
            amount: Number(formData.get("amount")),
            userAverageAmount: Number(formData.get("userAverageAmount")),
            transactionsLastMinute: Number(formData.get("transactionsLastMinute")),
            userActiveHours: activeHours
                .split(",")
                .map((value) => Number(value.trim()))
                .filter((value) => !Number.isNaN(value)),
            recentFailures: Number(formData.get("recentFailures")),
            newUser: formData.get("newUser") === "true",
            maxAllowed: Number(formData.get("maxAllowed")),
            transactionHour: Number(formData.get("transactionHour"))
        };

        await handleRequest({
            url: `${config.fraudBase}/api/fraud/evaluate`,
            method: "POST",
            payload,
            container: elements.fraudResult,
            transform: (data) => ({
                Decision: withRiskPill(data.decision, data.riskScore),
                "Risk Score": data.riskScore,
                Reasons: Array.isArray(data.reasons) && data.reasons.length
                    ? data.reasons.join(", ")
                    : "No explicit reasons returned"
            }),
            allowHtml: true
        });
    });

    elements.alertForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        setLoading(elements.alertResult, "Sending alert...");

        const formData = new FormData(event.currentTarget);
        const payload = {
            transactionId: Number(formData.get("transactionId")),
            userId: Number(formData.get("userId")),
            type: formData.get("type"),
            message: formData.get("message")
        };

        await handleRequest({
            url: `${config.alertBase}/alerts`,
            method: "POST",
            payload,
            container: elements.alertResult,
            transform: (data) => ({
                Status: data.status,
                Message: data.message
            })
        });
    });
}

function hydrateConfigInputs() {
    elements.configForm.transactionBase.value = config.transactionBase;
    elements.configForm.fraudBase.value = config.fraudBase;
    elements.configForm.alertBase.value = config.alertBase;
    elements.configForm.analyticsBase.value = config.analyticsBase;
}

async function loadAnalytics() {
    const dashboardPromise = fetchJson(`${config.analyticsBase}/analytics/dashboard`);
    const fraudPromise = fetchJson(`${config.analyticsBase}/analytics/fraud`);
    const dailyPromise = fetchJson(`${config.analyticsBase}/analytics/daily`);

    const [dashboard, fraud, daily] = await Promise.allSettled([
        dashboardPromise,
        fraudPromise,
        dailyPromise
    ]);

    const dashboardData = dashboard.status === "fulfilled" ? dashboard.value : getFallbackDashboard();
    const fraudData = fraud.status === "fulfilled" ? fraud.value : getFallbackFraudStats();
    const dailyData = daily.status === "fulfilled" ? daily.value : getFallbackDailyStats();

    elements.totalTransactions.textContent = formatNumber(dashboardData.totalTransactions);
    elements.totalAmount.textContent = formatCurrency(dashboardData.totalAmount);
    elements.successCount.textContent = formatNumber(dashboardData.successCount);
    elements.failedCount.textContent = formatNumber(dashboardData.failedCount);
    elements.flaggedCount.textContent = formatNumber(dashboardData.flaggedCount);
    elements.fraudRate.textContent = `${formatNumber(fraudData.fraudRate, 2)}%`;

    renderDailyChart(dailyData);
}

async function checkServices() {
    const services = [
        { label: "Transaction Service", base: config.transactionBase, path: "/api/transaction-service/1" },
        { label: "Fraud Service", base: config.fraudBase, path: "/api/fraud/evaluate" },
        { label: "Alert Service", base: config.alertBase, path: "/alerts" },
        { label: "Analytics Service", base: config.analyticsBase, path: "/analytics/dashboard" }
    ];

    const results = await Promise.all(
        services.map(async (service) => {
            try {
                await fetch(service.base + service.path, { method: "GET", mode: "cors" });
                return { ...service, healthy: true };
            } catch (error) {
                return { ...service, healthy: false };
            }
        })
    );

    renderServiceCards(results);
    const healthyCount = results.filter((service) => service.healthy).length;
    elements.serviceHealthDot.className = `status-dot ${healthyCount === results.length ? "is-healthy" : "is-unhealthy"}`;
}

function renderServiceCards(services = []) {
    const cards = services.length
        ? services
        : [
            { label: "Transaction Service", base: config.transactionBase, healthy: false },
            { label: "Fraud Service", base: config.fraudBase, healthy: false },
            { label: "Alert Service", base: config.alertBase, healthy: false },
            { label: "Analytics Service", base: config.analyticsBase, healthy: false }
        ];

    elements.serviceList.innerHTML = cards.map((service) => `
        <div class="service-item fade-in">
            <div>
                <strong>${service.label}</strong>
                <span>${service.base}</span>
            </div>
            <span class="badge ${service.healthy ? "badge--healthy" : "badge--down"}">
                ${service.healthy ? "Reachable" : "Check Service"}
            </span>
        </div>
    `).join("");
}

async function handleRequest({ url, method, payload, container, transform, allowHtml = false }) {
    try {
        const data = await fetchJson(url, method, payload);
        renderKeyValueCard(container, transform(data), allowHtml);
    } catch (error) {
        renderError(container, error.message);
    }
}

async function fetchJson(url, method = "GET", payload) {
    const response = await fetch(url, {
        method,
        headers: {
            "Content-Type": "application/json"
        },
        body: payload ? JSON.stringify(payload) : undefined
    });

    const text = await response.text();
    const data = text ? JSON.parse(text) : {};

    if (!response.ok) {
        throw new Error(data.message || `Request failed with status ${response.status}`);
    }

    return data;
}

function renderKeyValueCard(container, data, allowHtml = false) {
    container.innerHTML = "";
    const wrapper = document.createElement("div");
    wrapper.className = "kv-list fade-in";

    Object.entries(data).forEach(([key, value]) => {
        const row = elements.kvTemplate.content.firstElementChild.cloneNode(true);
        row.querySelector(".kv-row__key").textContent = key;

        const valueNode = row.querySelector(".kv-row__value");
        if (allowHtml && typeof value === "string" && value.includes("<")) {
            valueNode.innerHTML = value;
        } else {
            valueNode.textContent = value ?? "--";
        }

        wrapper.appendChild(row);
    });

    container.appendChild(wrapper);
}

function renderError(container, message) {
    container.innerHTML = `
        <div class="kv-list fade-in">
            <div class="kv-row">
                <span class="kv-row__key">Status</span>
                <span class="kv-row__value">Request failed</span>
            </div>
            <div class="kv-row">
                <span class="kv-row__key">Reason</span>
                <span class="kv-row__value">${message}</span>
            </div>
        </div>
    `;
}

function setLoading(container, message) {
    container.innerHTML = `<p class="result-card__placeholder">${message}</p>`;
}

function renderDailyChart(stats) {
    const safeStats = Array.isArray(stats) && stats.length ? stats : getFallbackDailyStats();
    const maxCount = Math.max(...safeStats.map((item) => item.count), 1);

    elements.dailyChart.innerHTML = safeStats.map((item) => {
        const height = Math.max(16, Math.round((item.count / maxCount) * 160));
        return `
            <article class="bar fade-in">
                <span class="bar__value">${formatNumber(item.count)}</span>
                <div class="bar__fill" style="height:${height}px"></div>
                <span class="bar__label">${formatDateLabel(item.date)}</span>
            </article>
        `;
    }).join("");

    const total = safeStats.reduce((sum, item) => sum + item.totalAmount, 0);
    elements.dailySummary.textContent = `${safeStats.length} day window | ${formatCurrency(total)} tracked`;
}

function withRiskPill(decision, riskScore) {
    const normalized = String(decision || "UNKNOWN").toUpperCase();
    let toneClass = "risk-pill--watch";

    if (riskScore >= 75 || normalized.includes("DECLINE")) {
        toneClass = "risk-pill--danger";
    } else if (riskScore <= 30 || normalized.includes("APPROVE")) {
        toneClass = "risk-pill--safe";
    }

    return `<span class="risk-pill ${toneClass}">${normalized}</span>`;
}

function normalizeBaseUrl(value) {
    return String(value || "").replace(/\/$/, "");
}

function formatCurrency(value) {
    return new Intl.NumberFormat("en-US", {
        style: "currency",
        currency: "USD",
        maximumFractionDigits: 2
    }).format(Number(value || 0));
}

function formatNumber(value, fractionDigits = 0) {
    return new Intl.NumberFormat("en-US", {
        minimumFractionDigits: fractionDigits,
        maximumFractionDigits: fractionDigits
    }).format(Number(value || 0));
}

function formatDateLabel(value) {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return value;
    }

    return date.toLocaleDateString("en-US", {
        month: "short",
        day: "numeric"
    });
}

function getFallbackDashboard() {
    return {
        totalTransactions: 1248,
        totalAmount: 296540.34,
        successCount: 1102,
        failedCount: 81,
        flaggedCount: 65
    };
}

function getFallbackFraudStats() {
    return {
        fraudRate: 5.21,
        flaggedTransactions: 65
    };
}

function getFallbackDailyStats() {
    return [
        { date: "2026-03-24", count: 140, totalAmount: 30210 },
        { date: "2026-03-25", count: 165, totalAmount: 39420 },
        { date: "2026-03-26", count: 150, totalAmount: 34600 },
        { date: "2026-03-27", count: 173, totalAmount: 40230 },
        { date: "2026-03-28", count: 184, totalAmount: 43100 },
        { date: "2026-03-29", count: 196, totalAmount: 45690 },
        { date: "2026-03-30", count: 240, totalAmount: 53300 }
    ];
}
