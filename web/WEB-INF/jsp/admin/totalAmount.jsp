<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<main>
    <h2 class="mb-4"><i class="bi bi-cash-stack me-2"></i>Bank Statistics</h2>

    <!-- Debug: Show raw data (temporary) -->
    <%--
    <div class="alert alert-info">
        <strong>DEBUG:</strong><br>
        Total Balance: ${totalBalance}<br>
        TxStats: ${txStats}<br>
        Daily Data Size: ${fn:length(dailyData)}<br>
        Daily Data: ${dailyData}
    </div>
    --%>

    <!-- Total Balance Card -->
    <div class="row mb-4">
        <div class="col-md-6">
            <div class="card shadow text-center">
                <div class="card-body">
                    <h3 class="card-title">Total Bank Balance</h3>
                    <p class="display-4 text-success">
                        $<fmt:formatNumber value="${totalBalance}" type="number" minFractionDigits="2"/>
                    </p>
                    <small class="text-muted">Aggregate of all user accounts</small>
                </div>
            </div>
        </div>

        <!-- Transaction Stats Summary -->
        <div class="col-md-6">
            <div class="card shadow">
                <div class="card-body">
                    <h3 class="card-title"><i class="bi bi-arrow-left-right me-2"></i>Transaction Summary</h3>
                    <div class="row text-center mt-3">
                        <div class="col-4">
                            <h4 class="text-success">$<fmt:formatNumber value="${txStats.total_deposits != null ? txStats.total_deposits : 0}" type="number" minFractionDigits="0"/></h4>
                            <small class="text-muted">Deposits</small>
                        </div>
                        <div class="col-4">
                            <h4 class="text-danger">$<fmt:formatNumber value="${txStats.total_withdrawals != null ? txStats.total_withdrawals : 0}" type="number" minFractionDigits="0"/></h4>
                            <small class="text-muted">Withdrawals</small>
                        </div>
                        <div class="col-4">
                            <h4 class="text-primary">$<fmt:formatNumber value="${txStats.total_transfers != null ? txStats.total_transfers : 0}" type="number" minFractionDigits="0"/></h4>
                            <small class="text-muted">Transfers</small>
                        </div>
                    </div>
                    <hr>
                    <div class="text-center">
                        <strong>Total Transactions: <span class="badge bg-info">${txStats.transaction_count != null ? txStats.transaction_count : 0}</span></strong>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Charts Row -->
    <div class="row mb-4">
        <!-- Transaction Types Donut Chart -->
        <div class="col-md-6">
            <div class="card shadow h-100">
                <div class="card-body">
                    <h5 class="card-title"><i class="bi bi-pie-chart me-2"></i>Transaction Distribution</h5>
                    <div style="position: relative; height: 250px;">
                        <canvas id="transactionTypeChart"></canvas>
                    </div>
                </div>
            </div>
        </div>

        <!-- Daily Transaction Volume Line Chart -->
        <div class="col-md-6">
            <div class="card shadow h-100">
                <div class="card-body">
                    <h5 class="card-title"><i class="bi bi-graph-up me-2"></i>Daily Transaction Volume (Last 30 Days)</h5>
                    <div style="position: relative; height: 250px;">
                        <canvas id="dailyVolumeChart"></canvas>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Back Button -->
    <div class="text-center mt-3">
        <a href="${pageContext.request.contextPath}/admin/panel" class="btn btn-primary">
            <i class="bi bi-arrow-left me-2"></i>Back to Dashboard
        </a>
    </div>
</main>

<!-- Chart.js Library -->
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>

<script>
    // Wait for DOM to be fully loaded
    document.addEventListener('DOMContentLoaded', function() {
        try {
            // Safely convert JSP EL expressions to JavaScript numbers
            // Use a function to safely get numeric values from EL
            const getNumber = (elValue, def) => {
                const val = elValue != null ? elValue : def;
                return parseFloat(val) || def;
            };

            // Prepare data from server
            const txStats = {
                deposits: getNumber(${txStats.total_deposits}, 0),
                withdrawals: getNumber(${txStats.total_withdrawals}, 0),
                transfers: getNumber(${txStats.total_transfers}, 0)
            };

            console.log('Chart data loaded:', txStats);

            // Parse daily data from JSTL
            let dailyData = [];
            <c:if test="${not empty dailyData}">
            dailyData = [
                <c:forEach var="day" items="${dailyData}" varStatus="loop">
                {
                    date: '${day.date}',
                    count: ${day.count},
                    total: ${day.totalAmount}
                }<c:if test="${!loop.last}">,</c:if>
                </c:forEach>
            ];
            </c:if>

            console.log('Daily data:', dailyData);

            // Check if Chart.js is loaded
            if (typeof Chart === 'undefined') {
                throw new Error('Chart.js library not loaded. Please check internet connection.');
            }

            // Configure Chart.js defaults
            Chart.defaults.color = '#6c757d';
            Chart.defaults.font.family = '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif';

            // ===== 1. Transaction Type Donut Chart =====
            const typeCtx = document.getElementById('transactionTypeChart');
            if (!typeCtx) {
                console.error('Donut chart canvas not found!');
                return;
            }

            const typeChart = new Chart(typeCtx, {
                type: 'doughnut',
                data: {
                    labels: ['Deposits', 'Withdrawals', 'Transfers'],
                    datasets: [{
                        data: [txStats.deposits, txStats.withdrawals, txStats.transfers],
                        backgroundColor: [
                            'rgba(25, 135, 84, 0.8)',
                            'rgba(231, 76, 60, 0.8)',
                            'rgba(52, 152, 219, 0.8)'
                        ],
                        borderColor: [
                            'rgba(25, 135, 84, 1)',
                            'rgba(231, 76, 60, 1)',
                            'rgba(52, 152, 219, 1)'
                        ],
                        borderWidth: 2
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'bottom',
                        },
                        tooltip: {
                            callbacks: {
                                label: function(context) {
                                    const value = context.raw;
                                    if (value === 0) return '';
                                    return context.label + ': $' + value.toLocaleString('en-US', {
                                        minimumFractionDigits: 2,
                                        maximumFractionDigits: 2
                                    });
                                }
                            }
                        }
                    }
                }
            });

            // ===== 2. Daily Transaction Volume Line Chart =====
            const volumeCtx = document.getElementById('dailyVolumeChart');
            if (!volumeCtx) {
                console.error('Line chart canvas not found!');
                return;
            }

            if (dailyData.length === 0) {
                // Show message if no data
                volumeCtx.parentElement.innerHTML =
                    '<div class="text-center py-5 text-muted">No transaction data available for the last 30 days</div>';
            } else {
                // Prepare labels and data arrays
                const labels = dailyData.map(d => {
                    const date = new Date(d.date);
                    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
                });
                const counts = dailyData.map(d => parseInt(d.count) || 0);
                const amounts = dailyData.map(d => parseFloat(d.total) || 0);

                const volumeChart = new Chart(volumeCtx, {
                    type: 'line',
                    data: {
                        labels: labels,
                        datasets: [
                            {
                                label: 'Transaction Count',
                                data: counts,
                                borderColor: 'rgba(0, 212, 255, 1)',
                                backgroundColor: 'rgba(0, 212, 255, 0.1)',
                                yAxisID: 'y',
                                tension: 0.4,
                                fill: true
                            },
                            {
                                label: 'Total Amount ($)',
                                data: amounts,
                                borderColor: 'rgba(255, 159, 64, 1)',
                                backgroundColor: 'rgba(255, 159, 64, 0.1)',
                                yAxisID: 'y1',
                                tension: 0.4,
                                fill: true
                            }
                        ]
                    },
                    options: {
                        responsive: true,
                        maintainAspectRatio: false,
                        interaction: {
                            mode: 'index',
                            intersect: false,
                        },
                        scales: {
                            y: {
                                type: 'linear',
                                display: true,
                                position: 'left',
                                title: {
                                    display: true,
                                    text: 'Count'
                                },
                                beginAtZero: true,
                                ticks: {
                                    stepSize: 1,
                                    callback: function(value) {
                                        return Math.floor(value);
                                    }
                                }
                            },
                            y1: {
                                type: 'linear',
                                display: true,
                                position: 'right',
                                title: {
                                    display: true,
                                    text: 'Amount ($)'
                                },
                                beginAtZero: true,
                                grid: {
                                    drawOnChartArea: false,
                                },
                            }
                        },
                        plugins: {
                            legend: {
                                position: 'top',
                            },
                            tooltip: {
                                callbacks: {
                                    label: function(context) {
                                        let label = context.dataset.label || '';
                                        if (label) {
                                            label += ': ';
                                        }
                                        if (context.parsed.y !== null) {
                                            if (context.datasetIndex === 0) {
                                                label += Math.floor(context.parsed.y) + ' transactions';
                                            } else {
                                                label += '$' + context.parsed.y.toLocaleString('en-US', {
                                                    minimumFractionDigits: 2,
                                                    maximumFractionDigits: 2
                                                });
                                            }
                                        }
                                        return label;
                                    }
                                }
                            }
                        }
                    }
                });
            }

            console.log('Charts initialized successfully');

        } catch (error) {
            console.error('Chart initialization error:', error);
            const alertDiv = document.createElement('div');
            alertDiv.className = 'alert alert-danger';
            alertDiv.innerHTML = '<strong>Error loading charts:</strong> ' + error.message +
                                 '<br>Please check browser console (F12) for details.';
            document.body.insertAdjacentHTML('beforeend', alertDiv.outerHTML);
        }
    });
</script>

</div> <!-- Close container -->
</body>
</html>
