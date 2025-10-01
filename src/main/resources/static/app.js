const API_BASE_URL = 'http://localhost:8080/api';

const ALGORITHM_CONFIG = {
    'token-bucket': { limit: 10, endpoint: '/token-bucket' },
    'fixed-window': { limit: 5, endpoint: '/fixed-window' },
    'sliding-window': { limit: 8, endpoint: '/sliding-window' },
    'leaky-bucket': { limit: 6, endpoint: '/leaky-bucket' }
};

let updateIntervals = {};

// Switch between tabs
function switchTab(algorithm) {
    // Update tab buttons
    document.querySelectorAll('.tab').forEach(tab => {
        tab.classList.remove('active');
    });
    event.target.classList.add('active');

    // Update content panels
    document.querySelectorAll('.content-panel').forEach(panel => {
        panel.classList.remove('active');
    });
    document.getElementById(algorithm).classList.add('active');

    // Stop all update intervals
    Object.values(updateIntervals).forEach(interval => clearInterval(interval));
    updateIntervals = {};

    // Start updating quota for current algorithm
    updateQuota(algorithm);
    updateIntervals[algorithm] = setInterval(() => updateQuota(algorithm), 2000);
}

// Send a single request
async function sendRequest(algorithm) {
    const config = ALGORITHM_CONFIG[algorithm];
    const timestamp = new Date().toLocaleTimeString();

    try {
        const response = await fetch(API_BASE_URL + config.endpoint);
        const data = await response.json();

        if (response.ok) {
            addLog(algorithm, 'success', `✓ Request successful at ${timestamp}`);
        } else {
            const retryAfter = data.data?.retryAfterSeconds || 0;
            addLog(algorithm, 'error', `✗ Rate limit exceeded at ${timestamp}. Retry after ${retryAfter}s`);
        }

        await updateQuota(algorithm);
    } catch (error) {
        addLog(algorithm, 'error', `✗ Error: ${error.message}`);
    }
}

// Send burst of requests
async function sendBurst(algorithm, count) {
    const button = event.target;
    button.disabled = true;

    addLog(algorithm, 'success', `🚀 Sending ${count} requests...`);

    for (let i = 0; i < count; i++) {
        await sendRequest(algorithm);
        await new Promise(resolve => setTimeout(resolve, 100)); // Small delay between requests
    }

    button.disabled = false;
    addLog(algorithm, 'success', `✓ Burst complete (${count} requests sent)`);
}

// Update quota information
async function updateQuota(algorithm) {
    try {
        const response = await fetch(`${API_BASE_URL}/quota/${algorithm}`);
        const data = await response.json();

        const config = ALGORITHM_CONFIG[algorithm];
        const limit = config.limit;
        const remaining = data.remaining;
        const resetSeconds = data.resetInSeconds;

        // Update stats
        document.getElementById(`${algorithm}-remaining`).textContent = remaining;
        document.getElementById(`${algorithm}-reset`).textContent = `${resetSeconds}s`;

        // Update progress bar
        const percentage = (remaining / limit) * 100;
        const progressBar = document.getElementById(`${algorithm}-progress`);
        progressBar.style.width = `${percentage}%`;
        progressBar.textContent = `${Math.round(percentage)}%`;

        // Change color based on quota
        if (percentage > 50) {
            progressBar.style.background = 'linear-gradient(90deg, #4caf50 0%, #45a049 100%)';
        } else if (percentage > 20) {
            progressBar.style.background = 'linear-gradient(90deg, #ff9800 0%, #f57c00 100%)';
        } else {
            progressBar.style.background = 'linear-gradient(90deg, #f44336 0%, #d32f2f 100%)';
        }

    } catch (error) {
        console.error('Error updating quota:', error);
    }
}

// Add log entry
function addLog(algorithm, type, message) {
    const logContainer = document.getElementById(`${algorithm}-log`);
    const timestamp = new Date().toLocaleTimeString();

    const logEntry = document.createElement('div');
    logEntry.className = `log-entry ${type}`;
    logEntry.innerHTML = `<span class="timestamp">[${timestamp}]</span>${message}`;

    logContainer.insertBefore(logEntry, logContainer.firstChild);

    // Keep only last 50 entries
    while (logContainer.children.length > 50) {
        logContainer.removeChild(logContainer.lastChild);
    }
}

// Clear log
function clearLog(algorithm) {
    const logContainer = document.getElementById(`${algorithm}-log`);
    logContainer.innerHTML = '';
    addLog(algorithm, 'success', '📋 Log cleared');
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    // Start quota updates for the active tab
    updateQuota('token-bucket');
    updateIntervals['token-bucket'] = setInterval(() => updateQuota('token-bucket'), 2000);

    // Add welcome message
    addLog('token-bucket', 'success', '🎉 Rate Limiter Demo ready! Click "Send Request" to test.');
});

// Cleanup intervals on page unload
window.addEventListener('beforeunload', () => {
    Object.values(updateIntervals).forEach(interval => clearInterval(interval));
});
