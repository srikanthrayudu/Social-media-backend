// Dashboard JavaScript

let categoryChart = null;
let interleavingChart = null;

// Category colors mapping with gradients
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

document.addEventListener('DOMContentLoaded', () => {
    initCharts();

    document.getElementById('fetchFeedBtn').addEventListener('click', fetchFeed);
    document.getElementById('simulateFlowBtn').addEventListener('click', () => {
        window.location.href = '/flow';
    });
});

function initCharts() {
    // Category Distribution Chart
    const categoryCtx = document.getElementById('categoryChart').getContext('2d');
    categoryChart = new Chart(categoryCtx, {
        type: 'doughnut',
        data: {
            labels: [],
            datasets: [{
                data: [],
                backgroundColor: [],
                borderWidth: 3,
                borderColor: '#151b2d',
                hoverBorderWidth: 0,
                hoverOffset: 8
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '65%',
            plugins: {
                legend: {
                    position: 'right',
                    labels: {
                        color: '#94a3b8',
                        padding: 15,
                        font: { size: 12, weight: '500' },
                        usePointStyle: true,
                        pointStyle: 'circle'
                    }
                },
                tooltip: {
                    backgroundColor: 'rgba(21, 27, 45, 0.95)',
                    titleColor: '#f8fafc',
                    bodyColor: '#94a3b8',
                    borderColor: '#2d3a5c',
                    borderWidth: 1,
                    padding: 12,
                    cornerRadius: 8,
                    displayColors: true,
                    boxPadding: 6
                }
            },
            animation: {
                animateRotate: true,
                animateScale: true
            }
        }
    });

    // Interleaving Chart (Bar showing category sequence)
    const interleavingCtx = document.getElementById('interleavingChart').getContext('2d');
    interleavingChart = new Chart(interleavingCtx, {
        type: 'bar',
        data: {
            labels: [],
            datasets: [{
                label: 'Category at Position',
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
            indexAxis: 'x',
            plugins: {
                legend: { display: false },
                tooltip: {
                    backgroundColor: 'rgba(21, 27, 45, 0.95)',
                    titleColor: '#f8fafc',
                    bodyColor: '#94a3b8',
                    borderColor: '#2d3a5c',
                    borderWidth: 1,
                    padding: 12,
                    cornerRadius: 8
                }
            },
            scales: {
                y: {
                    display: false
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

async function fetchFeed() {
    const userId = document.getElementById('userId').value;
    const count = document.getElementById('reelCount').value;

    // Add loading state to button
    const btn = document.getElementById('fetchFeedBtn');
    btn.disabled = true;
    btn.innerHTML = '⏳ Loading...';

    updateStatus('loading', '⏳', 'Fetching...');

    try {
        const response = await fetch(`/api/dashboard/feed?userId=${userId}&count=${count}`);
        const data = await response.json();

        if (data.error) {
            updateStatus('error', '❌', 'Error: ' + data.error);
            return;
        }

        updateStatus('success', '✅', 'Success');
        updateDashboard(data);

    } catch (error) {
        updateStatus('error', '❌', 'Failed: ' + error.message);
    } finally {
        // Restore button state
        btn.disabled = false;
        btn.innerHTML = '🚀 Fetch Feed';
    }
}

function updateStatus(type, icon, text) {
    const statusCard = document.getElementById('statusCard');
    statusCard.querySelector('.status-icon').textContent = icon;
    statusCard.querySelector('.status-text').textContent = text;
}

function updateDashboard(data) {
    console.log('📊 Updating dashboard with data:', data);

    // Update status cards
    document.getElementById('timeCard').querySelector('.status-text').textContent = data.fetchTimeMs + ' ms';
    document.getElementById('reelCountCard').querySelector('.status-text').textContent = data.actualCount;
    document.getElementById('categoryCountCard').querySelector('.status-text').textContent =
        Object.keys(data.analysis.categoryDistribution).length;

    // Update info badges
    document.getElementById('interleavingScore').textContent =
        `Interleaving Score: ${data.analysis.interleavingScore}%`;
    document.getElementById('avgScore').textContent =
        `Avg Score: ${data.analysis.avgScore.toFixed(3)}`;

    console.log('📈 Updating category chart...');
    // Update category chart
    updateCategoryChart(data.analysis.categoryDistribution);

    console.log('📊 Updating interleaving chart...');
    // Update interleaving chart
    updateInterleavingChart(data.reels);

    console.log('🎬 Updating category sequence...');
    // Update category sequence preview
    updateCategorySequence(data.analysis.categorySequencePreview);

    console.log('🎞️ Updating feed grid...');
    // Update feed grid
    updateFeedGrid(data.reels);

    console.log('✅ Dashboard update complete');
}

    // Update analysis
    document.getElementById('totalViews').textContent = formatNumber(data.analysis.totalViews);
    document.getElementById('totalLikes').textContent = formatNumber(data.analysis.totalLikes);
    document.getElementById('totalShares').textContent = formatNumber(data.analysis.totalShares);
    document.getElementById('scoreRange').textContent =
        `${data.analysis.minScore.toFixed(2)} - ${data.analysis.maxScore.toFixed(2)}`;
}

function updateCategoryChart(distribution) {
    const labels = Object.keys(distribution);
    const values = Object.values(distribution);
    const colors = labels.map(cat => categoryColors[cat] || categoryColors['Unknown']);

    categoryChart.data.labels = labels;
    categoryChart.data.datasets[0].data = values;
    categoryChart.data.datasets[0].backgroundColor = colors;
    categoryChart.update();
}

function updateInterleavingChart(reels) {
    const first20 = reels.slice(0, 20);
    const labels = first20.map((_, i) => i + 1);
    const colors = first20.map(r => categoryColors[r.category] || categoryColors['Unknown']);
    const data = first20.map(() => 1); // All same height, color shows category

    interleavingChart.data.labels = labels;
    interleavingChart.data.datasets[0].data = data;
    interleavingChart.data.datasets[0].backgroundColor = colors;
    interleavingChart.update();
}

function updateCategorySequence(sequence) {
    const container = document.getElementById('sequenceItems');
    container.innerHTML = sequence.map(cat => {
        const colorClass = 'cat-' + cat.toLowerCase().replace(/[^a-z]/g, '');
        return `<span class="sequence-item ${colorClass}">${cat}</span>`;
    }).join('');
}

function updateFeedGrid(reels) {
    const grid = document.getElementById('feedGrid');

    if (!reels || reels.length === 0) {
        grid.innerHTML = '<div class="feed-placeholder"><p>No reels found</p></div>';
        return;
    }

    grid.innerHTML = reels.map((reel, index) => {
        const colorClass = 'cat-' + (reel.category || 'unknown').toLowerCase().replace(/[^a-z]/g, '');
        return `
            <div class="reel-card">
                <div class="reel-header">
                    <span class="reel-title">#${index + 1} ${reel.title || 'Untitled'}</span>
                    <span class="reel-category ${colorClass}">${reel.category || 'Unknown'}</span>
                </div>
                <div class="reel-stats">
                    <span>👁️ ${formatNumber(reel.views)}</span>
                    <span>❤️ ${formatNumber(reel.likes)}</span>
                    <span>🔄 ${formatNumber(reel.shares)}</span>
                    <span>⏱️ ${reel.watchTime}s</span>
                </div>
                <div class="reel-score">
                    ML Score: <strong>${reel.score.toFixed(4)}</strong>
                </div>
            </div>
        `;
    }).join('');
}

function formatNumber(num) {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
}

