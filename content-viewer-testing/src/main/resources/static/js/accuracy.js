// Accuracy Analysis JavaScript - Enhanced UI

let comparisonChart = null;
let categoryAccuracyChart = null;
let profileComparisonChart = null;
let selectedProfile = 'tech';
let profiles = {};

const categoryColors = {
    'Photography': '#ec4899',
    'Technology': '#3b82f6',
    'Travel': '#10b981',
    'Food': '#f59e0b',
    'Fashion': '#8b5cf6',
    'Gaming': '#ef4444',
    'Sports': '#06b6d4',
    'Health': '#22c55e',
    'Education': '#6366f1',
    'ArtAndDesign': '#f43f5e',
    'Business': '#64748b',
    'Music': '#a855f7',
    'Science': '#14b8a6',
    'Politics': '#dc2626',
    'Lifestyle': '#eab308',
    'Unknown': '#475569'
};

// Chart.js global configuration
Chart.defaults.color = '#94a3b8';
Chart.defaults.font.family = "'Inter', 'Segoe UI', sans-serif";

// Global tooltip styling
const tooltipConfig = {
    backgroundColor: 'rgba(21, 27, 45, 0.95)',
    titleColor: '#f8fafc',
    bodyColor: '#94a3b8',
    borderColor: '#2d3a5c',
    borderWidth: 1,
    padding: 12,
    cornerRadius: 8,
    displayColors: true,
    boxPadding: 6
};

document.addEventListener('DOMContentLoaded', () => {
    initCharts();
    loadProfiles();
    checkAuthStatus();

    document.getElementById('loginBtn').addEventListener('click', loginWithDemo);
    document.getElementById('runAccuracyBtn').addEventListener('click', runAccuracyAnalysis);
    document.getElementById('compareAllBtn').addEventListener('click', compareAllProfiles);
});

function initCharts() {
    // Comparison Chart (Expected vs Actual)
    const compCtx = document.getElementById('comparisonChart').getContext('2d');
    comparisonChart = new Chart(compCtx, {
        type: 'bar',
        data: {
            labels: [],
            datasets: [
                {
                    label: 'Expected %',
                    data: [],
                    backgroundColor: 'rgba(99, 102, 241, 0.8)',
                    borderColor: '#6366f1',
                    borderWidth: 2,
                    borderRadius: 6,
                    borderSkipped: false
                },
                {
                    label: 'Actual %',
                    data: [],
                    backgroundColor: 'rgba(16, 185, 129, 0.8)',
                    borderColor: '#10b981',
                    borderWidth: 2,
                    borderRadius: 6,
                    borderSkipped: false
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    labels: {
                        color: '#94a3b8',
                        font: { size: 12, weight: '500' },
                        usePointStyle: true,
                        padding: 20
                    }
                },
                tooltip: tooltipConfig
            },
            scales: {
                y: {
                    beginAtZero: true,
                    max: 40,
                    ticks: {
                        color: '#94a3b8',
                        font: { size: 11 }
                    },
                    grid: { color: 'rgba(45, 58, 92, 0.5)' }
                },
                x: {
                    ticks: {
                        color: '#94a3b8',
                        maxRotation: 45,
                        font: { size: 11 }
                    },
                    grid: { display: false }
                }
            },
            animation: {
                duration: 800,
                easing: 'easeOutQuart'
            }
        }
    });

    // Category Accuracy Chart
    const accCtx = document.getElementById('categoryAccuracyChart').getContext('2d');
    categoryAccuracyChart = new Chart(accCtx, {
        type: 'bar',
        data: {
            labels: [],
            datasets: [{
                label: 'Accuracy %',
                data: [],
                backgroundColor: [],
                borderWidth: 0,
                borderRadius: 6,
                borderSkipped: false
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            indexAxis: 'y',
            plugins: {
                legend: { display: false },
                tooltip: tooltipConfig
            },
            scales: {
                x: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        color: '#94a3b8',
                        font: { size: 11 }
                    },
                    grid: { color: 'rgba(45, 58, 92, 0.5)' }
                },
                y: {
                    ticks: {
                        color: '#94a3b8',
                        font: { size: 11, weight: '500' }
                    },
                    grid: { display: false }
                }
            },
            animation: {
                duration: 800,
                easing: 'easeOutQuart'
            }
        }
    });

    // Profile Comparison Chart
    const profCtx = document.getElementById('profileComparisonChart').getContext('2d');
    profileComparisonChart = new Chart(profCtx, {
        type: 'bar',
        data: {
            labels: [],
            datasets: [{
                label: 'Weighted Accuracy %',
                data: [],
                backgroundColor: [],
                borderWidth: 0,
                borderRadius: 8,
                borderSkipped: false
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: tooltipConfig
            },
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100,
                    ticks: {
                        color: '#94a3b8',
                        font: { size: 11 }
                    },
                    grid: { color: 'rgba(45, 58, 92, 0.5)' }
                },
                x: {
                    ticks: {
                        color: '#94a3b8',
                        font: { size: 11, weight: '500' }
                    },
                    grid: { display: false }
                }
            },
            animation: {
                duration: 800,
                easing: 'easeOutQuart'
            }
        }
    });
}

async function loadProfiles() {
    try {
        const response = await fetch('/api/dashboard/profiles');
        profiles = await response.json();
        renderProfiles();
    } catch (error) {
        console.error('Failed to load profiles:', error);
        document.getElementById('profilesGrid').innerHTML =
            '<div class="error">Failed to load profiles</div>';
    }
}

function renderProfiles() {
    const grid = document.getElementById('profilesGrid');

    const profileIcons = {
        'tech': '💻',
        'entertainment': '🎵',
        'fitness': '💪',
        'creative': '🎨',
        'news': '📰',
        'equal': '⚖️'
    };

    grid.innerHTML = Object.entries(profiles).map(([key, profile]) => `
        <div class="profile-card ${key === selectedProfile ? 'selected' : ''}"
             data-profile="${key}" onclick="selectProfile('${key}')">
            <div class="profile-icon">${profileIcons[key] || '👤'}</div>
            <h4>${profile.name}</h4>
            <p class="profile-desc">${profile.description}</p>
            <div class="profile-weights">
                ${Object.entries(profile.categoryWeights)
                    .sort((a, b) => b[1] - a[1])
                    .slice(0, 4)
                    .map(([cat, weight]) => `
                        <span class="weight-pill">${cat}: ${(weight * 100).toFixed(0)}%</span>
                    `).join('')}
                ${Object.keys(profile.categoryWeights).length > 4 ?
                    `<span class="weight-pill more">+${Object.keys(profile.categoryWeights).length - 4} more</span>` : ''}
            </div>
        </div>
    `).join('');
}

function selectProfile(profileKey) {
    selectedProfile = profileKey;

    // Update UI with animation
    document.querySelectorAll('.profile-card').forEach(card => {
        card.classList.toggle('selected', card.dataset.profile === profileKey);
    });
}

async function checkAuthStatus() {
    try {
        const response = await fetch('/api/dashboard/auth/status');
        const data = await response.json();
        updateAuthUI(data.authenticated, data.userId);
    } catch (error) {
        updateAuthUI(false, null);
    }
}

function updateAuthUI(authenticated, userId) {
    const statusEl = document.getElementById('authStatus');
    const loginBtn = document.getElementById('loginBtn');

    if (authenticated) {
        statusEl.innerHTML = `
            <span class="status-icon">✅</span>
            <span class="status-text">Authenticated (User: ${userId})</span>
        `;
        loginBtn.textContent = '✓ Logged In';
        loginBtn.disabled = true;
        loginBtn.classList.add('btn-success');
    } else {
        statusEl.innerHTML = `
            <span class="status-icon">⚠️</span>
            <span class="status-text">Not authenticated</span>
        `;
        loginBtn.textContent = '🔑 Login with Demo Credentials';
        loginBtn.disabled = false;
    }
}

async function loginWithDemo() {
    const btn = document.getElementById('loginBtn');
    btn.disabled = true;
    btn.textContent = '⏳ Logging in...';

    try {
        const response = await fetch('/api/dashboard/auth/login', {
            method: 'POST'
        });
        const data = await response.json();

        if (data.success) {
            updateAuthUI(true, data.userId);
            if (data.userId) {
                document.getElementById('accuracyUserId').value = data.userId;
            }
        } else {
            alert('Login failed: ' + data.error);
            updateAuthUI(false, null);
        }
    } catch (error) {
        alert('Login failed: ' + error.message);
        updateAuthUI(false, null);
    }
}

async function runAccuracyAnalysis() {
    const userId = document.getElementById('accuracyUserId').value;
    const count = document.getElementById('accuracyCount').value;

    const btn = document.getElementById('runAccuracyBtn');
    btn.disabled = true;
    btn.textContent = '⏳ Analyzing...';

    try {
        const response = await fetch(
            `/api/dashboard/accuracy?userId=${userId}&count=${count}&profile=${selectedProfile}`
        );
        const data = await response.json();

        if (data.error) {
            alert('Analysis failed: ' + data.error);
            return;
        }

        displayAccuracyResults(data);

    } catch (error) {
        alert('Analysis failed: ' + error.message);
    } finally {
        btn.disabled = false;
        btn.textContent = '🎯 Analyze Accuracy';
    }
}

function displayAccuracyResults(data) {
    document.getElementById('accuracyResults').style.display = 'block';
    document.getElementById('comparisonResults').style.display = 'none';

    // Update summary
    document.querySelector('#accuracySummary .summary-text').innerHTML = `
        <div class="summary-header">
            <strong>Profile:</strong> ${data.profileName}
        </div>
        <div class="summary-message">${data.summary}</div>
    `;

    // Update metrics with animation
    animateValue('overallAccuracy', 0, data.overallAccuracy, '%');
    animateValue('weightedAccuracy', 0, data.weightedAccuracy, '%');
    document.getElementById('avgDeviation').textContent = data.averageDeviation + '%';
    document.getElementById('fetchTime').textContent = data.fetchTimeMs;

    // Update gauges
    updateGauge('overallGauge', data.overallAccuracy);
    updateGauge('weightedGauge', data.weightedAccuracy);

    // Update color based on accuracy
    const accuracyCards = document.querySelectorAll('.accuracy-card .metric-value');
    accuracyCards.forEach(card => {
        const value = parseFloat(card.textContent);
        if (value >= 80) card.style.color = '#10b981';
        else if (value >= 60) card.style.color = '#f59e0b';
        else card.style.color = '#ef4444';
    });

    // Update charts
    updateComparisonChart(data);
    updateCategoryAccuracyChart(data.categoryAccuracies);

    // Update table
    updateAccuracyTable(data.categoryAccuracies);

    // Scroll to results
    document.getElementById('accuracyResults').scrollIntoView({ behavior: 'smooth' });
}

function animateValue(elementId, start, end, suffix = '') {
    const element = document.getElementById(elementId);
    const duration = 1000;
    const startTime = performance.now();

    function update(currentTime) {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);
        const easeProgress = 1 - Math.pow(1 - progress, 3); // easeOutCubic
        const current = start + (end - start) * easeProgress;
        element.textContent = current.toFixed(1) + suffix;

        if (progress < 1) {
            requestAnimationFrame(update);
        }
    }

    requestAnimationFrame(update);
}

function updateGauge(elementId, value) {
    const gauge = document.getElementById(elementId);
    let color;
    if (value >= 80) color = '#10b981';
    else if (value >= 60) color = '#f59e0b';
    else color = '#ef4444';

    gauge.innerHTML = `
        <div class="gauge-bar" style="width: 0%; background: linear-gradient(90deg, ${color}, ${color}cc);"></div>
    `;

    // Animate the gauge
    setTimeout(() => {
        gauge.querySelector('.gauge-bar').style.width = value + '%';
    }, 100);
}

function updateComparisonChart(data) {
    const categories = Object.keys(data.expectedPercentages);
    const expected = categories.map(c => data.expectedPercentages[c]);
    const actual = categories.map(c => data.actualPercentages[c] || 0);

    comparisonChart.data.labels = categories;
    comparisonChart.data.datasets[0].data = expected;
    comparisonChart.data.datasets[1].data = actual;
    comparisonChart.update();
}

function updateCategoryAccuracyChart(categoryAccuracies) {
    const sorted = [...categoryAccuracies].sort((a, b) => b.accuracy - a.accuracy);

    categoryAccuracyChart.data.labels = sorted.map(c => c.category);
    categoryAccuracyChart.data.datasets[0].data = sorted.map(c => c.accuracy);
    categoryAccuracyChart.data.datasets[0].backgroundColor = sorted.map(c => {
        if (c.accuracy >= 80) return 'rgba(16, 185, 129, 0.8)';
        if (c.accuracy >= 60) return 'rgba(245, 158, 11, 0.8)';
        return 'rgba(239, 68, 68, 0.8)';
    });
    categoryAccuracyChart.update();
}

function updateAccuracyTable(categoryAccuracies) {
    const tbody = document.querySelector('#accuracyTable tbody');

    tbody.innerHTML = categoryAccuracies.map(ca => {
        let accuracyClass = 'accuracy-good';
        if (ca.accuracy < 60) accuracyClass = 'accuracy-bad';
        else if (ca.accuracy < 80) accuracyClass = 'accuracy-medium';

        const color = categoryColors[ca.category] || categoryColors['Unknown'];

        return `
            <tr>
                <td>
                    <span class="sequence-item" style="background: linear-gradient(135deg, ${color}, ${color}dd); color: white;">
                        ${ca.category}
                    </span>
                </td>
                <td>${ca.expectedPercentage}%</td>
                <td>${ca.actualPercentage}%</td>
                <td>${ca.expectedCount}</td>
                <td>${ca.actualCount}</td>
                <td>${ca.deviation}%</td>
                <td class="${accuracyClass}">${ca.accuracy}%</td>
            </tr>
        `;
    }).join('');
}

async function compareAllProfiles() {
    const userId = document.getElementById('accuracyUserId').value;
    const count = document.getElementById('accuracyCount').value;

    const btn = document.getElementById('compareAllBtn');
    btn.disabled = true;
    btn.textContent = '⏳ Comparing...';

    try {
        const response = await fetch(
            `/api/dashboard/accuracy/compare?userId=${userId}&count=${count}`
        );
        const data = await response.json();

        if (data.error) {
            alert('Comparison failed: ' + data.error);
            return;
        }

        displayComparisonResults(data);

    } catch (error) {
        alert('Comparison failed: ' + error.message);
    } finally {
        btn.disabled = false;
        btn.textContent = '📊 Compare All Profiles';
    }
}

function displayComparisonResults(data) {
    document.getElementById('accuracyResults').style.display = 'none';
    document.getElementById('comparisonResults').style.display = 'block';

    const grid = document.getElementById('comparisonGrid');

    const profileIcons = {
        'tech': '💻',
        'entertainment': '🎵',
        'fitness': '💪',
        'creative': '🎨',
        'news': '📰',
        'equal': '⚖️'
    };

    grid.innerHTML = data.profileSummaries.map((summary, index) => {
        let badgeClass = 'badge-good';
        if (summary.weightedAccuracy < 60) badgeClass = 'badge-bad';
        else if (summary.weightedAccuracy < 80) badgeClass = 'badge-medium';

        return `
            <div class="comparison-card ${index === 0 ? 'best-match' : ''}" style="animation-delay: ${index * 0.1}s;">
                ${index === 0 ? '<div class="best-badge">🏆 Best Match</div>' : ''}
                <div class="comparison-icon">${profileIcons[summary.profileId] || '👤'}</div>
                <h4>${summary.profileName}</h4>
                <div class="comparison-accuracy ${badgeClass}">
                    ${summary.weightedAccuracy}%
                </div>
                <p class="comparison-summary">${summary.summary}</p>
            </div>
        `;
    }).join('');

    // Update comparison chart
    profileComparisonChart.data.labels = data.profileSummaries.map(s => s.profileName);
    profileComparisonChart.data.datasets[0].data = data.profileSummaries.map(s => s.weightedAccuracy);
    profileComparisonChart.data.datasets[0].backgroundColor = data.profileSummaries.map((s, i) => {
        if (i === 0) return 'rgba(16, 185, 129, 0.9)'; // Best match highlighted
        if (s.weightedAccuracy >= 80) return 'rgba(16, 185, 129, 0.7)';
        if (s.weightedAccuracy >= 60) return 'rgba(245, 158, 11, 0.7)';
        return 'rgba(239, 68, 68, 0.7)';
    });
    profileComparisonChart.update();

    // Scroll to results
    document.getElementById('comparisonResults').scrollIntoView({ behavior: 'smooth' });
}

