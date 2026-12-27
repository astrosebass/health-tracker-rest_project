<template id="statistics-overview">
  <app-layout>
    <div class="container mt-4 mb-5">

      <h3>Statistics</h3>
      <p class="text-muted">Application statistics and usage trends.</p>

      <!-- Summary cards -->
      <div class="row mb-4">

        <div class="col-md-6 mb-3">
          <div class="card h-100">
            <div class="card-body">
              <h6 class="text-muted">Total Users</h6>
              <h2>{{ totals.totalUsers }}</h2>
            </div>
          </div>
        </div>

        <div class="col-md-6 mb-3">
          <div class="card h-100">
            <div class="card-body">
              <h6 class="text-muted">Total Activities</h6>
              <h2>{{ totals.totalActivities }}</h2>
            </div>
          </div>
        </div>

      </div>

      <!-- Period selector -->
      <div class="d-flex justify-content-end align-items-center mb-4">
        <label for="statistics-period" class="me-2 fw-semibold">
          Chart period:
        </label>

        <select
            id="statistics-period"
            class="form-select"
            style="max-width: 160px"
            v-model="period">

          <option value="daily">Daily</option>
          <option value="weekly">Weekly</option>
          <option value="monthly">Monthly</option>

        </select>
      </div>

      <!-- Activities chart -->
      <div class="card mb-4">
        <div class="card-header">
          Activities Created
        </div>
        <div class="card-body">
          <div style="height: 300px">
            <canvas ref="activitiesChart"></canvas>
          </div>
        </div>
      </div>

      <!-- Users chart -->
      <div class="card mb-4">
        <div class="card-header">
          Users Created
        </div>
        <div class="card-body">
          <div style="height: 300px">
            <canvas ref="usersChart"></canvas>
          </div>
        </div>
      </div>

      <!-- Logins chart -->
      <div class="card mb-4">
        <div class="card-header">
          User Logins
        </div>
        <div class="card-body">
          <div style="height: 300px">
            <canvas ref="loginsChart"></canvas>
          </div>
        </div>
      </div>

    </div>
  </app-layout>
</template>

<script>
app.component("statistics-overview", {
  template: "#statistics-overview",

  data() {
    return {
      period: "daily",

      totals: {
        totalUsers: 0,
        totalActivities: 0
      },

      activities: [],
      users: [],
      logins: []
    };
  },

  created() {
    this.fetchTotals();
    this.fetchChartData();
  },

  watch: {
    period() {
      this.fetchChartData();
    }
  },

  beforeUnmount() {
    this.destroyCharts();
  },

  methods: {

    fetchTotals() {
      axios.get("/api/statistics/totals")
          .then(response => {
            this.totals = response.data;
          })
          .catch(error => {
            console.error("Error fetching statistics totals:", error);
          });
    },

    fetchChartData() {
      const period = this.period;

      Promise.all([
        axios.get(`/api/statistics/activities?period=${period}`),
        axios.get(`/api/statistics/users?period=${period}`),
        axios.get(`/api/statistics/logins?period=${period}`)
      ])
          .then(([activitiesResponse, usersResponse, loginsResponse]) => {

            this.activities = activitiesResponse.data;
            this.users = usersResponse.data;
            this.logins = loginsResponse.data;

            this.$nextTick(() => {
              this.renderCharts();
            });

          })
          .catch(error => {
            console.error("Error fetching chart statistics:", error);
          });
    },

    destroyCharts() {
      [
        this.$refs.activitiesChart,
        this.$refs.usersChart,
        this.$refs.loginsChart
      ].forEach(canvas => {
        if (canvas) {
          const chart = Chart.getChart(canvas);

          if (chart) {
            chart.destroy();
          }
        }
      });
    },

    createLineChart(canvas, label, statistics) {

      if (!canvas) return;

      const existingChart = Chart.getChart(canvas);

      if (existingChart) {
        existingChart.destroy();
      }

      new Chart(canvas, {
        type: "line",

        data: {
          labels: statistics.map(item => item.date),

          datasets: [{
            label: label,
            data: statistics.map(item => item.count),

            borderColor: "#4C9B65",
            backgroundColor: "rgba(76, 155, 101, 0.12)",

            borderWidth: 2,
            tension: 0.3,
            fill: true,

            pointRadius: 3,
            pointHoverRadius: 6
          }]
        },

        options: {
          responsive: true,
          maintainAspectRatio: false,

          interaction: {
            intersect: false,
            mode: "index"
          },

          plugins: {
            legend: {
              display: false
            }
          },

          scales: {
            y: {
              beginAtZero: true,

              ticks: {
                precision: 0
              }
            }
          }
        }
      });
    },

    renderCharts() {

      this.createLineChart(
          this.$refs.activitiesChart,
          "Activities Created",
          this.activities
      );

      this.createLineChart(
          this.$refs.usersChart,
          "Users Created",
          this.users
      );

      this.createLineChart(
          this.$refs.loginsChart,
          "User Logins",
          this.logins
      );
    }
  }
});
</script>