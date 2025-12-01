// Flow Simulation JavaScript - Enhanced UI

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

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('runFlowBtn').addEventListener('click', runFlowSimulation);
    document.getElementById('resetFlowBtn').addEventListener('click', resetFlow);
});

async function runFlowSimulation() {
    const userId = document.getElementById('flowUserId').value;
    const count = document.getElementById('flowCount').value;

    // Disable buttons during simulation
    const runBtn = document.getElementById('runFlowBtn');
    const resetBtn = document.getElementById('resetFlowBtn');
    runBtn.disabled = true;
    resetBtn.disabled = true;
    runBtn.textContent = '⏳ Running...';

    // Reset all steps
    resetFlow();

    // Animate through steps with varying durations
    const steps = document.querySelectorAll('.flow-step');
    const stepDurations = [600, 800, 1200, 1000, 700, 600]; // Different timing per step

    for (let i = 0; i < steps.length; i++) {
        const step = steps[i];
        step.classList.add('active');
        step.querySelector('.step-status').textContent = '⏳';

        // Scroll step into view
        step.scrollIntoView({ behavior: 'smooth', block: 'center' });

        // Wait based on step complexity
        await sleep(stepDurations[i] || 800);

        // Mark as completed with animation
        step.classList.remove('active');
        step.classList.add('completed');
        step.querySelector('.step-status').textContent = '✅';

        // Small delay before next step
        await sleep(200);
    }

    // Now actually fetch the data
    try {
        const response = await fetch(`/api/dashboard/simulate-flow?userId=${userId}&count=${count}`);
        const data = await response.json();

        // Show results with animation
        showResults(data);

    } catch (error) {
        console.error('Flow simulation failed:', error);
        alert('Flow simulation failed: ' + error.message);
    }

    // Re-enable buttons
    runBtn.disabled = false;
    resetBtn.disabled = false;
    runBtn.textContent = '▶️ Run Flow Simulation';
}

function resetFlow() {
    const steps = document.querySelectorAll('.flow-step');
    steps.forEach((step, index) => {
        // Add slight delay for cascading effect
        setTimeout(() => {
            step.classList.remove('active', 'completed');
            step.querySelector('.step-status').textContent = '⏳';
        }, index * 50);
    });

    document.getElementById('resultSection').style.display = 'none';
}

function showResults(data) {
    const resultSection = document.getElementById('resultSection');
    resultSection.style.display = 'block';

    // Update stats
    document.getElementById('resultTime').textContent = data.fetchTimeMs;
    document.getElementById('resultCount').textContent = data.reels ? data.reels.length : 0;
    document.getElementById('resultCategories').textContent =
        data.analysis ? Object.keys(data.analysis.categoryDistribution).length : 0;
    document.getElementById('resultInterleaving').textContent =
        data.analysis ? data.analysis.interleavingScore + '%' : '--';

    // Update sequence
    if (data.analysis && data.analysis.categorySequencePreview) {
        const sequenceContainer = document.getElementById('resultSequence');
        sequenceContainer.innerHTML = data.analysis.categorySequencePreview.map(cat => {
            const colorClass = 'cat-' + cat.toLowerCase().replace(/[^a-z]/g, '');
            return `<span class="sequence-item ${colorClass}">${cat}</span>`;
        }).join('');
    }

    // Scroll to results
    resultSection.scrollIntoView({ behavior: 'smooth' });
}

function sleep(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

