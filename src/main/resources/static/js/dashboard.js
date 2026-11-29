async function fetchData() {
    const dashboard = document.getElementById('dashboard');
    const lastUpdated = document.getElementById('last-updated');
    
    try {
        const response = await fetch('/camel/api/aggregated');
        if (!response.ok) throw new Error('Failed to fetch data');
        
        const result = await response.json();
        renderDashboard(result.data);
        lastUpdated.innerText = 'Last updated: ' + new Date(result.timestamp).toLocaleTimeString();
        
        // Fetch health status
        fetchHealth();
    } catch (error) {
        console.error(error);
        dashboard.innerHTML = `
            <div class="card" style="grid-column: 1/-1; border-color: var(--danger);">
                <div class="card-title" style="color: var(--danger);">System Error</div>
                <div class="card-value">Unable to aggregate data sources. Please check backend status.</div>
            </div>
        `;
    }
}

function renderDashboard(data) {
    const dashboard = document.getElementById('dashboard');
    dashboard.innerHTML = '';

    if (!data) return;

    // User Section
    const userCard = createCard('User Identity', [
        { label: 'Name', value: data.name ?? '' },
        { label: 'ID', value: data.id ?? '' },
        { label: 'Email', value: data.email ?? '' }
    ]);
    dashboard.appendChild(userCard);

    // Order Section
    const formattedAmount = data.amount != null ? `$${Number(data.amount).toLocaleString('en-US', {minimumFractionDigits: 2, maximumFractionDigits: 2})}` : '';
    const orderCard = createCard('Latest Order', [
        { label: 'Order ID', value: data.orderId ?? '' },
        { label: 'Amount', value: formattedAmount },
        { label: 'Status', value: data.status ?? '', isStatus: true }
    ]);
    dashboard.appendChild(orderCard);

    // Inventory Section
    const inventoryCard = createCard('Stock Inventory', [
        { label: 'Warehouse', value: data.warehouse ?? '' },
        { label: 'Stock Count', value: data.stockCount ?? '' }
    ]);
    dashboard.appendChild(inventoryCard);
}

function createCard(title, items) {
    const card = document.createElement('div');
    card.className = 'card animate-fade';
    
    const titleDiv = document.createElement('div');
    titleDiv.className = 'card-title';
    titleDiv.textContent = title;
    card.appendChild(titleDiv);

    items.forEach(item => {
        const row = document.createElement('div');
        row.className = 'data-row';

        const label = document.createElement('span');
        label.className = 'data-label';
        label.textContent = item.label;

        const val = document.createElement('span');
        val.className = 'data-value';
        val.textContent = item.value;
        if (item.isStatus) {
            val.style.color = 'var(--success)';
        }

        row.appendChild(label);
        row.appendChild(val);
        card.appendChild(row);
    });
    
    return card;
}

async function fetchHealth() {
    try {
        const response = await fetch('/camel/api/health');
        const healthData = await response.json();
        updateSystemStatus(healthData);
    } catch (error) {
        console.error('Health check failed', error);
    }
}

function updateSystemStatus(health) {
    // Update the main system operational badge
    const badge = document.querySelector('.status-badge');
    const isAllUp = Object.values(health).every(v => v === 'UP');
    
    if (isAllUp) {
        badge.innerHTML = '<div class="status-dot"></div>System Operational';
        badge.style.color = 'var(--success)';
        badge.style.background = 'rgba(16, 185, 129, 0.1)';
    } else {
        badge.innerHTML = '<div class="status-dot" style="background: var(--danger)"></div>Degraded Performance';
        badge.style.color = 'var(--danger)';
        badge.style.background = 'rgba(239, 68, 68, 0.1)';
    }
}

let wsReconnectDelayMs = 5000;
const WS_MAX_RECONNECT_DELAY_MS = 60000;

function initWebSocket() {
    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const socket = new WebSocket(`${wsProtocol}//${window.location.host}/ws/aggregated-updates`);

    socket.onopen = function() {
        wsReconnectDelayMs = 5000;
    };

    socket.onmessage = function(event) {
        console.log('Live update received');
        const result = JSON.parse(event.data);
        renderDashboard(result.data);
        document.getElementById('last-updated').innerText = 'Live Update: ' + new Date(result.timestamp).toLocaleTimeString();
        fetchHealth();
        logActivity('Event received from Kafka [api-events]. Aggregating...');
    };

    socket.onclose = function() {
        console.warn(`WebSocket closed. Retrying in ${wsReconnectDelayMs / 1000}s...`);
        const delay = wsReconnectDelayMs;
        wsReconnectDelayMs = Math.min(wsReconnectDelayMs * 2, WS_MAX_RECONNECT_DELAY_MS);
        setTimeout(initWebSocket, delay);
    };
}

function logActivity(message) {
    const log = document.getElementById('activity-log');
    const entry = document.createElement('div');
    entry.innerText = `> [${new Date().toLocaleTimeString()}] ${message}`;
    log.prepend(entry);
    if (log.children.length > 10) log.lastElementChild.remove();
}

// Initial fetch & init (authenticate via HTTP Basic before upgrading WebSocket)
fetchData().finally(() => initWebSocket());
