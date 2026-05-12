// LearnFlow — Main JS

// Auto-hide toast after 3 seconds
document.addEventListener('DOMContentLoaded', function () {
    const toast = document.getElementById('toast');
    if (toast && toast.classList.contains('show')) {
        setTimeout(() => toast.classList.remove('show'), 3000);
    }
});
