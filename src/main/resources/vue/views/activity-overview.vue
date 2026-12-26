<template id="activity-overview">
  <app-layout>
    <div class="container mt-4">
      <h3>Registered Activities</h3>

      <div class="table-responsive">
        <table class="table table-hover">
          <thead>
          <tr>
            <th @click="sortBy('id')" role="button">
              ID <i :class="sortIcon('id')"></i>
            </th>
            <th @click="sortBy('description')" role="button">
              Description <i :class="sortIcon('description')"></i>
            </th>
            <th @click="sortBy('duration')" role="button">
              Duration (minutes) <i :class="sortIcon('duration')"></i>
            </th>
            <th @click="sortBy('calories')" role="button">
              Calories <i :class="sortIcon('calories')"></i>
            </th>
            <th @click="sortBy('started')" role="button">
              Started <i :class="sortIcon('started')"></i>
            </th>
            <th @click="sortBy('userId')" role="button">
              User ID <i :class="sortIcon('userId')"></i>
            </th>
            <th class="text-end">Actions</th>
          </tr>
          </thead>

        <tbody>
        <tr v-for="activity in paginatedActivities" :key="activity.id">
          <td>{{ activity.id }}</td>
          <td>{{ activity.description }}</td>
          <td>{{ activity.duration }}</td>
          <td>{{ activity.calories }}</td>
          <td>{{ activity.started }}</td>
          <td>{{ activity.userId }}</td>
          <td class="text-end">
            <button
                class="btn btn-info btn-simple btn-link"
                title="Delete Activity"
                @click="deleteActivity(activity)">
              <i class="fas fa-trash" aria-hidden="true"></i>
            </button>
          </td>
        </tr>

        <tr v-if="sortedActivities.length === 0">
          <td colspan="6" class="text-center text-muted">
            No activities found.
          </td>
        </tr>
        </tbody>
      </table>
        <div class="d-flex justify-content-between align-items-center mt-3">

          <button
              class="btn btn-outline-primary"
              @click="previousPage"
              :disabled="currentPage === 1">
            Previous
          </button>

          <span>
              Page {{ currentPage }} of {{ totalPages }}
            </span>

          <button
              class="btn btn-outline-primary"
              @click="nextPage"
              :disabled="currentPage === totalPages">
            Next
          </button>

        </div>
      </div>

    </div>
  </app-layout>
</template>

<script>
app.component("activity-overview", {
  template: "#activity-overview",
  data: () => ({
    activities: [],
    sortKey: 'id',
    sortDirection: 'asc',
    currentPage: 1,
    pageSize: 25
  }),
  created() {
    this.fetchActivities();
  },
  computed: {
    sortedActivities() {
      return [...this.activities].sort((a, b) => {
        const valueA = a[this.sortKey];
        const valueB = b[this.sortKey];

        let comparison;

        if (['id', 'duration', 'calories', 'userId'].includes(this.sortKey)) {
          comparison = Number(valueA) - Number(valueB);
        } else {
          comparison = String(valueA ?? '').localeCompare(
              String(valueB ?? ''),
              undefined,
              { sensitivity: 'base' }
          );
        }

        return this.sortDirection === 'asc'
            ? comparison
            : -comparison;
      });
    },
    paginatedActivities() {
      const start = (this.currentPage - 1) * this.pageSize;

      return this.sortedActivities.slice(
          start,
          start + this.pageSize
      );
    },

    totalPages() {
      return Math.ceil(this.sortedActivities.length / this.pageSize);
    }
  },
  methods: {
    sortBy(key) {
      if (this.sortKey === key) {
        this.sortDirection =
            this.sortDirection === 'asc' ? 'desc' : 'asc';
      } else {
        this.sortKey = key;
        this.sortDirection = 'asc';
      }
    },

    sortIcon(key) {
      if (this.sortKey !== key) {
        return 'fas fa-sort text-muted';
      }

      return this.sortDirection === 'asc'
          ? 'fas fa-sort-up'
          : 'fas fa-sort-down';
    },
    fetchActivities: function () {
      axios.get("/api/activities")
          .then(res => this.activities = res.data)
          .catch(() => alert("Error while fetching activities"));
    },
    deleteActivity: function (activity) {
      if (confirm("Are you sure you want to delete this activity?")) {
        axios.delete(`/api/activities/${activity.id}`)
            .then(() => {
              this.activities = this.activities.filter(
                  item => item.id !== activity.id
              );
            })
            .catch(error => {
              console.error("Error deleting activity:", error);
              alert("Error while deleting activity.");
            });
      }
    },
    previousPage() {
      if (this.currentPage > 1) {
        this.currentPage--;
      }
    },

    nextPage() {
      if (this.currentPage < this.totalPages) {
        this.currentPage++;
      }
    }
  }
});
</script>