// ============================================================
// СОСТОЯНИЕ ИГРЫ НА ФРОНТЕ
// ============================================================

// Текущий выбранный магазин (объект из бэкенда) или null.
let currentShop = null;

// Список всех магазинов.
let shops = [];

// Список товаров текущего магазина.
let products = [];

// Список правил автоматизации текущего магазина.
let rules = [];

// Список коэффициентов адаптации текущего магазина.
let adaptations = [];

// Список операций текущего магазина.
let operations = [];

// ============================================================
// УТИЛИТЫ
// ============================================================

// Короткая обертка над fetch. Возвращает JSON.
// Если ответ не ok, бросает ошибку с текстом.
async function api(url, options) {
    // Выполняем запрос.
    const response = await fetch(url, options);
    // Если статус не 2xx, читаем текст и бросаем ошибку.
    if (!response.ok) {
        const text = await response.text();
        throw new Error(text || "Ошибка запроса");
    }
    // Если тело пустое, вернем null.
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

// Показать всплывающее уведомление.
// text — текст, kind — тип (success, error, auto).
function toast(text, kind) {
    // Находим контейнер для тостов.
    const container = document.getElementById("toastContainer");
    // Создаем элемент.
    const el = document.createElement("div");
    // Базовый класс плюс модификатор.
    el.className = "toast " + (kind ? "toast-" + kind : "");
    // Текст уведомления.
    el.textContent = text;
    // Добавляем в контейнер.
    container.appendChild(el);
    // Через 3 секунды удаляем.
    setTimeout(() => el.remove(), 3000);
}

// Форматировать число с разделителями тысяч.
function fmt(value) {
    // Если null или undefined — вернем 0.
    if (value === null || value === undefined) return "0";
    // toLocaleString добавит пробелы между тысячами.
    return Number(value).toLocaleString("ru-RU");
}

// ============================================================
// ЗАГРУЗКА ДАННЫХ
// ============================================================

// Загрузить список магазинов и заполнить select.
async function loadShops() {
    // Запрос всех магазинов.
    shops = await api("/api/shops");
    // Находим select.
    const select = document.getElementById("shopSelect");
    // Очищаем его.
    select.innerHTML = "";
    // Для каждого магазина создаем option.
    shops.forEach(shop => {
        const option = document.createElement("option");
        option.value = shop.id;
        option.textContent = shop.name + " (" + shop.stage + ")";
        select.appendChild(option);
    });
    // Если магазины есть, выбираем первый и загружаем его данные.
    if (shops.length > 0) {
        select.value = shops[0].id;
        await selectShop(shops[0].id);
    } else {
        // Если магазинов нет, покажем подсказку.
        document.getElementById("shopName").textContent = "Нет магазинов";
    }
}

// Выбрать магазин по id и загрузить все его данные.
async function selectShop(shopId) {
    // Загружаем магазин.
    currentShop = await api("/api/shops/" + shopId);
    // Загружаем товары, правила, адаптацию и операции параллельно.
    const [p, r, a, o] = await Promise.all([
        api("/api/products?shopId=" + shopId),
        api("/api/automation/rules?shopId=" + shopId),
        api("/api/adaptation?shopId=" + shopId),
        api("/api/operations?shopId=" + shopId)
    ]);
    // Сохраняем в состояние.
    products = p;
    rules = r;
    adaptations = a;
    operations = o;
    // Отрисовываем все блоки.
    renderShop();
    renderProducts();
    renderOpProducts();
    renderRules();
    renderAdaptation();
    renderOperations();
    renderFilterProducts();
    renderSummary();
}

// ============================================================
// ОТРИСОВКА МАГАЗИНА
// ============================================================

// Отрисовать карточку магазина: этап, деньги, прогресс, мир.
function renderShop() {
    // Если магазина нет, выходим.
    if (!currentShop) return;
    // Название.
    document.getElementById("shopName").textContent = currentShop.name;
    // Этап: переводим на русский.
    const stageNames = { STALL: "ЛАРЕК", SHOP: "МАГАЗИН", CHAIN: "СЕТЬ" };
    document.getElementById("shopStage").textContent = stageNames[currentShop.stage] || currentShop.stage;
    // Деньги магазина.
    document.getElementById("shopMoney").textContent = fmt(currentShop.money);
    // Сколько забрал игрок.
    document.getElementById("playerWithdrawn").textContent = fmt(currentShop.withdrawnByPlayer);

    // Условия перехода на следующий этап.
    let nextStage = null;
    let progress = 0;
    let label = "Максимальный этап";
    if (currentShop.stage === "STALL") {
        nextStage = "SHOP";
        progress = Math.min(100, (currentShop.money / 1000) * 100);
        label = "До магазина: " + fmt(Math.max(0, 1000 - currentShop.money)) + " денег";
    } else if (currentShop.stage === "SHOP") {
        nextStage = "CHAIN";
        progress = Math.min(100, (currentShop.money / 5000) * 100);
        label = "До сети: " + fmt(Math.max(0, 5000 - currentShop.money)) + " денег";
    }
    // Обновляем полоску прогресса.
    document.getElementById("progressBar").style.width = progress + "%";
    document.getElementById("progressLabel").textContent = label;

    // Кнопка перехода. Показываем, если есть следующий этап и деньги хватает.
    const btn = document.getElementById("btnUpgrade");
    if (nextStage && progress >= 100) {
        btn.hidden = false;
        btn.dataset.next = nextStage;
    } else {
        btn.hidden = true;
    }

    // ============================================================
    // ВИЗУАЛ МИРА: полки и покупатели
    // ============================================================

    // Находим контейнер мира.
    const world = document.getElementById("world");
    // Очищаем.
    world.innerHTML = "";

    // Рисуем "витрину" магазина: задняя стенка.
    const stage = document.createElement("div");
    stage.className = "shop-stage-visual";
    world.appendChild(stage);

    // Количество полок: ларек — 1, магазин — 3, сеть — 5.
    const shelfCount = currentShop.stage === "STALL" ? 1
        : currentShop.stage === "SHOP" ? 3 : 5;

    // Создаем полки.
    for (let i = 0; i < shelfCount; i++) {
        const shelf = document.createElement("div");
        shelf.className = "shelf";

        // Товары на полке.
        products.forEach((p, idx) => {
            if (idx % shelfCount === i) {
                const item = document.createElement("div");
                // Пустой товар — приглушенный.
                item.className = "shelf-item " + (p.stock > 0 ? "" : "empty");
                // Название полностью, а не две буквы.
                item.textContent = p.name;
                // Маленькая подпись с остатком.
                const count = document.createElement("span");
                count.className = "shelf-count";
                count.textContent = p.stock;
                item.appendChild(count);
                shelf.appendChild(item);
            }
        });

        world.appendChild(shelf);
    }

    // Покупатели: рисуем как человечков (кружок + тело).
    const factor = adaptations.length > 0 ? adaptations[0].demandFactor : 1.0;
    const buyersCount = Math.round(3 + factor * 3);
    for (let i = 0; i < buyersCount; i++) {
        const buyer = document.createElement("div");
        buyer.className = "buyer";
        // Задержка для разной анимации.
        buyer.style.animationDelay = (i * 0.35) + "s";
        // Внутри два элемента: голова и тело.
        buyer.innerHTML = '<span class="buyer-head"></span><span class="buyer-body"></span>';
        world.appendChild(buyer);
    }
}

// ============================================================
// ОТРИСОВКА ТОВАРОВ
// ============================================================

// Отрисовать таблицу товаров с учетом поиска.
function renderProducts() {
    // Находим tbody.
    const tbody = document.querySelector("#productsTable tbody");
    // Очищаем.
    tbody.innerHTML = "";
    // Строка поиска.
    const query = document.getElementById("productSearch").value.trim().toLowerCase();
    // Фильтруем товары по имени.
    const filtered = products.filter(p => p.name.toLowerCase().includes(query));
    // Для каждого товара создаем строку.
    filtered.forEach(p => {
        const tr = document.createElement("tr");
        // Ячейки: имя, цена, закупка, остаток, действия.
        tr.innerHTML = `
            <td>${p.name}</td>
            <td>${fmt(p.price)}</td>
            <td>${fmt(p.cost)}</td>
            <td>${fmt(p.stock)}</td>
            <td>
                <button class="btn btn-ghost" data-supply="${p.id}">+10</button>
                <button class="btn btn-ghost" data-sale="${p.id}">-1</button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// Заполнить select товаров для операций.
function renderOpProducts() {
    // Находим select.
    const select = document.getElementById("opProduct");
    // Очищаем.
    select.innerHTML = "";
    // Для каждого товара создаем option.
    products.forEach(p => {
        const option = document.createElement("option");
        option.value = p.id;
        option.textContent = p.name + " (остаток " + p.stock + ")";
        select.appendChild(option);
    });
}

// ============================================================
// ОТРИСОВКА ПРАВИЛ АВТОМАТИЗАЦИИ
// ============================================================

// Отрисовать список правил.
function renderRules() {
    // Находим список.
    const list = document.getElementById("rulesList");
    // Очищаем.
    list.innerHTML = "";
    // Если правил нет, покажем подсказку.
    if (rules.length === 0) {
        list.innerHTML = '<li class="rule-item"><span class="rule-text">Правил пока нет</span></li>';
        return;
    }
    // Для каждого правила создаем элемент.
    rules.forEach(rule => {
        // Находим товар по id, чтобы показать имя.
        const product = products.find(p => p.id === rule.productId);
        const productName = product ? product.name : "товар " + rule.productId;
        const li = document.createElement("li");
        li.className = "rule-item";
        li.innerHTML = `
            <span class="rule-text">
                ${productName}: заказать ${rule.orderQuantity} при остатке <= ${rule.threshold}
            </span>
            <button class="btn btn-ghost" data-toggle-rule="${rule.id}" data-enabled="${rule.enabled}">
                ${rule.enabled ? "Выключить" : "Включить"}
            </button>
        `;
        list.appendChild(li);
    });
}

// ============================================================
// ОТРИСОВКА АДАПТАЦИИ
// ============================================================

// Отрисовать таблицу коэффициентов спроса.
function renderAdaptation() {
    // Находим tbody.
    const tbody = document.querySelector("#adaptationTable tbody");
    // Очищаем.
    tbody.innerHTML = "";
    // Для каждой записи адаптации создаем строку.
    adaptations.forEach(a => {
        // Находим товар по id.
        const product = products.find(p => p.id === a.productId);
        const productName = product ? product.name : "товар " + a.productId;
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${productName}</td>
            <td>${a.demandFactor.toFixed(2)}</td>
            <td>${a.salesCount}</td>
            <td><button class="btn btn-ghost" data-reset-adapt="${a.productId}">Сброс</button></td>
        `;
        tbody.appendChild(tr);
    });
}

// ============================================================
// ОТРИСОВКА ОПЕРАЦИЙ
// ============================================================

// Отрисовать историю операций с учетом фильтров.
function renderOperations() {
    // Находим tbody.
    const tbody = document.querySelector("#operationsTable tbody");
    // Очищаем.
    tbody.innerHTML = "";
    // Фильтр по типу.
    const typeFilter = document.getElementById("filterType").value;
    // Фильтр по товару.
    const productFilter = document.getElementById("filterProduct").value;
    // Фильтруем операции.
    const filtered = operations.filter(op => {
        if (typeFilter && op.type !== typeFilter) return false;
        if (productFilter && String(op.productId) !== productFilter) return false;
        return true;
    });
    // Для каждой операции создаем строку.
    filtered.forEach(op => {
        // Находим товар по id.
        const product = products.find(p => p.id === op.productId);
        const productName = product ? product.name : (op.productId ? "товар " + op.productId : "—");
        // Класс бейджа по типу.
        const badgeClass = op.type === "SUPPLY" ? "badge-supply"
            : op.type === "SALE" ? "badge-sale" : "badge-withdraw";
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${new Date(op.createdAt).toLocaleString("ru-RU")}</td>
            <td><span class="badge ${badgeClass}">${op.type}</span></td>
            <td>${productName}</td>
            <td>${fmt(op.quantity)}</td>
            <td>${fmt(op.amount)}</td>
            <td>${op.note || ""}</td>
        `;
        tbody.appendChild(tr);
    });
}

// Заполнить фильтр товаров в истории.
function renderFilterProducts() {
    // Находим select.
    const select = document.getElementById("filterProduct");
    // Очищаем, оставляя первый option "Все товары".
    select.innerHTML = '<option value="">Все товары</option>';
    // Добавляем товары.
    products.forEach(p => {
        const option = document.createElement("option");
        option.value = p.id;
        option.textContent = p.name;
        select.appendChild(option);
    });
}

// ============================================================
// СВЕРКА ИТОГОВ
// ============================================================

// Загрузить и отрисовать сверку.
async function renderSummary() {
    // Если магазина нет, выходим.
    if (!currentShop) return;
    // Запрос сверки.
    const s = await api("/api/operations/summary?shopId=" + currentShop.id);
    // Находим контейнер.
    const container = document.getElementById("summary");

    // Показываем минус только если сумма больше 0.
    const supplySign = s.totalSupply > 0 ? "-" : "";
    const withdrawSign = s.totalWithdrawn > 0 ? "-" : "";

    // Заполняем строками.
    container.innerHTML = `
        <div class="summary-row"><span class="label">Начальные деньги</span><span class="value">${fmt(s.initialMoney)}</span></div>
        <div class="summary-row"><span class="label">Продажи</span><span class="value">+${fmt(s.totalSales)}</span></div>
        <div class="summary-row"><span class="label">Поставки</span><span class="value">${supplySign}${fmt(s.totalSupply)}</span></div>
        <div class="summary-row"><span class="label">Выводы</span><span class="value">${withdrawSign}${fmt(s.totalWithdrawn)}</span></div>
        <div class="summary-row"><span class="label">Текущие деньги</span><span class="value">${fmt(s.currentMoney)}</span></div>
        <div class="summary-row ${s.consistent ? "consistent" : "inconsistent"}">
            <span class="label">Сходится</span>
            <span class="value">${s.consistent ? "да" : "нет"}</span>
        </div>
        <div class="summary-row"><span class="label">Забрал игрок</span><span class="value">${fmt(s.playerWithdrawn)}</span></div>
    `;
}

// ============================================================
// ОПЕРАЦИИ
// ============================================================

// Выполнить операцию и обновить экран.
async function performOperation(type) {
    // Если магазина нет, выходим.
    if (!currentShop) return;
    // id товара из select.
    const productId = Number(document.getElementById("opProduct").value);
    // Количество из поля.
    const quantity = Number(document.getElementById("opQuantity").value);
    // Тело запроса.
    const body = { shopId: currentShop.id, productId, quantity, type };
    try {
        // Отправляем.
        const res = await api("/api/operations", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
        // Показываем результат.
        document.getElementById("lastResult").textContent = res.message || "";
        // Если автоматизация сработала, покажем тост.
        if (res.automationTriggered) {
            toast(res.automationMessage || "Автоматизация сработала", "auto");
        }
        // Если сообщение об ошибке — покажем красный тост.
        if (res.message && (res.message.includes("Не хватает") || res.message.includes("Недостаточно"))) {
            toast(res.message, "error");
        } else {
            toast(res.message || "Готово", "success");
        }
        // Обновляем данные магазина.
        await selectShop(currentShop.id);
    } catch (e) {
        // Показываем ошибку.
        toast("Ошибка: " + e.message, "error");
    }
}

// ============================================================
// АВТОМАТИЗАЦИЯ
// ============================================================

// Создать правило через модалку.
function openRuleModal() {
    // Если нет товаров, предупредим.
    if (products.length === 0) {
        toast("Сначала добавьте товар", "error");
        return;
    }
    // Заголовок.
    document.getElementById("modalTitle").textContent = "Новое правило";
    // Тело: форма.
    const body = document.getElementById("modalBody");
    body.innerHTML = `
        <label class="field-label">Товар</label>
        <select id="ruleProduct" class="select">
            ${products.map(p => `<option value="${p.id}">${p.name}</option>`).join("")}
        </select>
        <label class="field-label">Порог остатка</label>
        <input id="ruleThreshold" class="input" type="number" min="0" value="5">
        <label class="field-label">Сколько заказать</label>
        <input id="ruleOrder" class="input" type="number" min="1" value="20">
        <button id="ruleSave" class="btn btn-upgrade">Сохранить</button>
    `;
    // Показываем модалку.
    document.getElementById("modalBackdrop").hidden = false;
    // Обработчик сохранения.
    document.getElementById("ruleSave").onclick = async () => {
        const productId = Number(document.getElementById("ruleProduct").value);
        const threshold = Number(document.getElementById("ruleThreshold").value);
        const orderQuantity = Number(document.getElementById("ruleOrder").value);
        try {
            await api("/api/automation/rules?shopId=" + currentShop.id +
                "&productId=" + productId +
                "&threshold=" + threshold +
                "&orderQuantity=" + orderQuantity,
                { method: "POST" });
            closeModal();
            toast("Правило создано", "success");
            await selectShop(currentShop.id);
        } catch (e) {
            toast("Ошибка: " + e.message, "error");
        }
    };
}

// Переключить правило.
async function toggleRule(ruleId, enabled) {
    try {
        await api("/api/automation/rules/" + ruleId + "/enabled?enabled=" + !enabled, { method: "PUT" });
        await selectShop(currentShop.id);
    } catch (e) {
        toast("Ошибка: " + e.message, "error");
    }
}

// ============================================================
// АДАПТАЦИЯ
// ============================================================

// Сбросить коэффициент спроса для товара.
async function resetAdaptation(productId) {
    try {
        await api("/api/adaptation/reset?shopId=" + currentShop.id + "&productId=" + productId, { method: "POST" });
        toast("Коэффициент сброшен", "success");
        await selectShop(currentShop.id);
    } catch (e) {
        toast("Ошибка: " + e.message, "error");
    }
}

// ============================================================
// ТОВАРЫ И МАГАЗИНЫ
// ============================================================

// Создать товар через модалку.
function openProductModal() {
    document.getElementById("modalTitle").textContent = "Новый товар";
    const body = document.getElementById("modalBody");
    body.innerHTML = `
        <label class="field-label">Название</label>
        <input id="pName" class="input" type="text" value="Хлеб">
        <label class="field-label">Цена продажи</label>
        <input id="pPrice" class="input" type="number" min="1" value="50">
        <label class="field-label">Закупочная цена</label>
        <input id="pCost" class="input" type="number" min="1" value="30">
        <label class="field-label">Начальный остаток</label>
        <input id="pStock" class="input" type="number" min="0" value="10">
        <button id="pSave" class="btn btn-upgrade">Сохранить</button>
    `;
    document.getElementById("modalBackdrop").hidden = false;
    document.getElementById("pSave").onclick = async () => {
        const name = document.getElementById("pName").value;
        const price = Number(document.getElementById("pPrice").value);
        const cost = Number(document.getElementById("pCost").value);
        const stock = Number(document.getElementById("pStock").value);
        try {
            await api("/api/products?shopId=" + currentShop.id +
                "&name=" + encodeURIComponent(name) +
                "&price=" + price +
                "&cost=" + cost +
                "&stock=" + stock,
                { method: "POST" });
            closeModal();
            toast("Товар добавлен", "success");
            await selectShop(currentShop.id);
        } catch (e) {
            toast("Ошибка: " + e.message, "error");
        }
    };
}

// Создать магазин через модалку.
function openShopModal() {
    document.getElementById("modalTitle").textContent = "Новый магазин";
    const body = document.getElementById("modalBody");
    body.innerHTML = `
        <label class="field-label">Название</label>
        <input id="sName" class="input" type="text" value="Ларек у дома">
        <label class="field-label">Начальные деньги</label>
        <input id="sMoney" class="input" type="number" min="1" value="1000">
        <button id="sSave" class="btn btn-upgrade">Сохранить</button>
    `;
    document.getElementById("modalBackdrop").hidden = false;
    document.getElementById("sSave").onclick = async () => {
        const name = document.getElementById("sName").value;
        const initialMoney = Number(document.getElementById("sMoney").value);
        try {
            await api("/api/shops?name=" + encodeURIComponent(name) + "&initialMoney=" + initialMoney, { method: "POST" });
            closeModal();
            toast("Магазин создан", "success");
            await loadShops();
        } catch (e) {
            toast("Ошибка: " + e.message, "error");
        }
    };
}

// Перейти на следующий этап.
async function upgradeStage() {
    const btn = document.getElementById("btnUpgrade");
    const next = btn.dataset.next;
    if (!next) return;
    try {
        await api("/api/shops/" + currentShop.id + "/stage?stage=" + next, { method: "PUT" });
        // Добавляем пульс карточке.
        document.getElementById("shopCard").classList.add("pulse");
        setTimeout(() => document.getElementById("shopCard").classList.remove("pulse"), 1000);
        toast("Этап повышен", "success");
        await selectShop(currentShop.id);
    } catch (e) {
        toast("Ошибка: " + e.message, "error");
    }
}

// ============================================================
// ГЕНЕРАЦИЯ ПОТОКА ОПЕРАЦИЙ
// ============================================================

// Сгенерировать N продаж случайных товаров.
async function generateFlow() {
    // Если магазина нет, выходим.
    if (!currentShop) return;
    // Сколько продаж.
    const count = Number(document.getElementById("genCount").value);
    try {
        // Для каждой продажи отправляем запрос.
        for (let i = 0; i < count; i++) {
            // Выбираем случайный товар.
            const product = products[Math.floor(Math.random() * products.length)];
            if (!product) break;
            // Количество: 1..3.
            const quantity = 1 + Math.floor(Math.random() * 3);
            // Отправляем продажу.
            await api("/api/operations", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ shopId: currentShop.id, productId: product.id, quantity, type: "SALE" })
            });
        }
        toast("Сгенерировано продаж: " + count, "success");
        await selectShop(currentShop.id);
    } catch (e) {
        toast("Ошибка: " + e.message, "error");
    }
}

// ============================================================
// МОДАЛКА
// ============================================================

// Закрыть модалку.
function closeModal() {
    document.getElementById("modalBackdrop").hidden = true;
}

// ============================================================
// ОБРАБОТЧИКИ СОБЫТИЙ
// ============================================================

// Запуск после загрузки страницы.
document.addEventListener("DOMContentLoaded", async () => {
    // Загружаем магазины.
    await loadShops();

    // Смена магазина в select.
    document.getElementById("shopSelect").addEventListener("change", async (e) => {
        await selectShop(Number(e.target.value));
    });

    // Кнопка нового магазина.
    document.getElementById("btnNewShop").addEventListener("click", openShopModal);

    // Кнопка нового товара.
    document.getElementById("btnNewProduct").addEventListener("click", openProductModal);

    // Кнопка нового правила.
    document.getElementById("btnNewRule").addEventListener("click", openRuleModal);

    // Кнопка перехода этапа.
    document.getElementById("btnUpgrade").addEventListener("click", upgradeStage);

    // Кнопки операций.
    document.getElementById("btnSupply").addEventListener("click", () => performOperation("SUPPLY"));
    document.getElementById("btnSale").addEventListener("click", () => performOperation("SALE"));
    document.getElementById("btnWithdraw").addEventListener("click", () => performOperation("WITHDRAW"));

    // Кнопка генерации.
    document.getElementById("btnGenerate").addEventListener("click", generateFlow);

    // Поиск по товарам.
    document.getElementById("productSearch").addEventListener("input", renderProducts);

    // Фильтры истории.
    document.getElementById("filterType").addEventListener("change", renderOperations);
    document.getElementById("filterProduct").addEventListener("change", renderOperations);

    // Закрытие модалки.
    document.getElementById("modalClose").addEventListener("click", closeModal);
    document.getElementById("modalBackdrop").addEventListener("click", (e) => {
        if (e.target.id === "modalBackdrop") closeModal();
    });

    // Делегирование кликов по кнопкам в таблицах.
    document.addEventListener("click", async (e) => {
        // Кнопки быстрой поставки/продажи в таблице товаров.
        if (e.target.dataset.supply) {
            const productId = Number(e.target.dataset.supply);
            await performQuick(productId, "SUPPLY", 10);
        }
        if (e.target.dataset.sale) {
            const productId = Number(e.target.dataset.sale);
            await performQuick(productId, "SALE", 1);
        }
        // Кнопка переключения правила.
        if (e.target.dataset.toggleRule) {
            const ruleId = Number(e.target.dataset.toggleRule);
            const enabled = e.target.dataset.enabled === "true";
            await toggleRule(ruleId, enabled);
        }
        // Кнопка сброса адаптации.
        if (e.target.dataset.resetAdapt) {
            const productId = Number(e.target.dataset.resetAdapt);
            await resetAdaptation(productId);
        }
    });
});

// Быстрая операция по товару из таблицы.
async function performQuick(productId, type, quantity) {
    try {
        const res = await api("/api/operations", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ shopId: currentShop.id, productId, quantity, type })
        });
        toast(res.message || "Готово", res.message && res.message.includes("Не") ? "error" : "success");
        await selectShop(currentShop.id);
    } catch (e) {
        toast("Ошибка: " + e.message, "error");
    }
}