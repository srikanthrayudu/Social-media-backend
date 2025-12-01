// Analytics JavaScript

let categoryPieChart = null;
let categoryBarChart = null;
let scoreChart = null;
let engagementChart = null;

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
    document.getElementById('runAnalyticsBtn').addEventListener('click', runAnalytics);
});

function initCharts() {
    // Category Pie Chart
    const pieCtx = document.getElementById('categoryPieChart').getContext('2d');
    categoryPieChart = new Chart(pieCtx, {
        type: 'pie',
        data: {
            labels: [],
            datasets: [{
                data: [],
                backgroundColor: [],
                borderWidth: 3,
                borderColor: '#151b2d',
                hoverOffset: 10
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'right',
                    labels: {
                        color: '#94a3b8',
                        padding: 12,
                        font: { size: 12, weight: '500' },
                        usePointStyle: true
                    }
                },
                tooltip: tooltipConfig
            },
            animation: {
                animateRotate: true,
                animateScale: true
            }
        }
    });
                    labels: { color: '#94a3b8', padding: 10 }
                }
            }
        }
    });

    // Category Bar Chart
    const barCtx = document.getElementById('categoryBarChart').getContext('2d');
    categoryBarChart = new Chart(barCtx, {
        type: 'bar',
        data: {
            labels: [],
            datasets: [{
                label: 'Number of Reels',
                data: [],
                backgroundColor: [],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { color: '#94a3b8' },
                    grid: { color: '#334155' }
                },
                x: {
                    ticks: { color: '#94a3b8', maxRotation: 45 },
                    grid: { display: false }
                }
            }
        }
    });

    // Score Distribution Chart
    const scoreCtx = document.getElementById('scoreChart').getContext('2d');
    scoreChart = new Chart(scoreCtx, {
        type: 'line',
        data: {
            labels: [],
            datasets: [{
                label: 'ML Score',
                data: [],
                borderColor: '#6366f1',
                backgroundColor: 'rgba(99, 102, 241, 0.1)',
                fill: true,
                tension: 0.4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { color: '#94a3b8' },
                    grid: { color: '#334155' }
                },
                x: {
                    title: { display: true, text: 'Reel Position', color: '#94a3b8' },
                    ticks: { color: '#94a3b8' },
                    grid: { display: false }
                }
            }
        }
    });

    // Engagement Chart
    const engCtx = document.getElementById('engagementChart').getContext('2d');
    engagementChart = new Chart(engCtx, {
        type: 'bar',
        data: {
            labels: ['Views', 'Likes', 'Shares'],
            datasets: [{
                label: 'Total Engagement',
                data: [0, 0, 0],
                backgroundColor: ['#3b82f6', '#ef4444', '#10b981'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        color: '#94a3b8',
                        callback: function(value) {
                            return formatNumber(value);
                        }
                    },
                    grid: { color: '#334155' }
                },
                x: {
                    ticks: { color: '#94a3b8' },
                    grid: { display: false }
                }
            }
        }
    });
}

async function runAnalytics() {
    const userId = document.getElementById('analyticsUserId').value;
    const count = document.getElementById('analyticsCount').value;

    const btn = document.getElementById('runAnalyticsBtn');
    btn.disabled = true;
    btn.textContent = '⏳ Analyzing...';

    try {
        const response = await fetch(`/api/dashboard/feed?userId=${userId}&count=${count}`);
        const data = await response.json();

        if (data.error) {
            alert('Error: ' + data.error);
            return;
        }

        updateAnalytics(data);

    } catch (error) {
        alert('Analysis failed: ' + error.message);
    } finally {
        btn.disabled = false;
        btn.textContent = '📊 Run Analysis';
    }
}

function updateAnalytics(data) {
    const reels = data.reels;
    const analysis = data.analysis;

    // Update metrics
    document.getElementById('metricTotalReels').textContent = reels.length;
    document.getElementById('metricCategories').textContent =
        Object.keys(analysis.categoryDistribution).length;
    document.getElementById('metricInterleaving').textContent =
        analysis.interleavingScore + '%';
    document.getElementById('metricAvgScore').textContent =
        analysis.avgScore.toFixed(3);

    // Update charts
    updateCategoryCharts(analysis.categoryDistribution);
    updateScoreChart(reels);
    updateEngagementChart(analysis);

    // Update interleaving analysis
    updateInterleavingAnalysis(reels, analysis);

    // Update table
    updateCategoryTable(analysis.categoryDistribution, reels.length);
}

function updateCategoryCharts(distribution) {
    const labels = Object.keys(distribution);
    const values = Object.values(distribution);
    const colors = labels.map(cat => categoryColors[cat] || categoryColors['Unknown']);

    // Pie chart
    categoryPieChart.data.labels = labels;
    categoryPieChart.data.datasets[0].data = values;
    categoryPieChart.data.datasets[0].backgroundColor = colors;
    categoryPieChart.update();

    // Bar chart
    categoryBarChart.data.labels = labels;
    categoryBarChart.data.datasets[0].data = values;
    categoryBarChart.data.datasets[0].backgroundColor = colors;
    categoryBarChart.update();
}

function updateScoreChart(reels) {
    const labels = reels.map((_, i) => i + 1);
    const scores = reels.map(r => r.score);

    scoreChart.data.labels = labels;
    scoreChart.data.datasets[0].data = scores;
    scoreChart.update();
}

function updateEngagementChart(analysis) {
    engagementChart.data.datasets[0].data = [
        analysis.totalViews,
        analysis.totalLikes,
        analysis.totalShares
    ];
    engagementChart.update();
}

function updateInterleavingAnalysis(reels, analysis) {
    // Category sequence display
    const sequenceContainer = document.getElementById('analyticsSequence');
    const sequence = reels.slice(0, 30).map(r => r.category || 'Unknown');

    sequenceContainer.innerHTML = sequence.map(cat => {
        const colorClass = 'cat-' + cat.toLowerCase().replace(/[^a-z]/g, '');
        return `<span class="sequence-item ${colorClass}">${cat}</span>`;
    }).join('');

    // Stats
    document.getElementById('consecutiveCount').textContent = analysis.consecutiveSameCategory;
    document.getElementById('interleavingScoreDetail').textContent = analysis.interleavingScore + '%';
    document.getElementById('transitionCount').textContent = reels.length - 1 - analysis.consecutiveSameCategory;
}

function updateCategoryTable(distribution, totalReels) {
    const tbody = document.querySelector('#categoryTable tbody');

    // Sort by count descending
    const sorted = Object.entries(distribution).sort((a, b) => b[1] - a[1]);

    tbody.innerHTML = sorted.map(([category, count]) => {
        const percentage = ((count / totalReels) * 100).toFixed(1);
        const color = categoryColors[category] || categoryColors['Unknown'];

        return `
            <tr>
                <td>
                    <span class="sequence-item" style="background: ${color}; color: white;">
                        ${category}
                    </span>
                </td>
                <td>${count}</td>
                <td>${percentage}%</td>
                <td>
                    <div class="progress-bar">
                        <div class="progress-fill" style="width: ${percentage}%; background: ${color};"></div>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function formatNumber(num) {
    if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
    if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
    return num.toString();
}

