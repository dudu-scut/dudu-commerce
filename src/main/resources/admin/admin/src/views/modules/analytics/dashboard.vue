<template>
  <div class="main-content">
    <div v-if="showFlag">
      <!-- 用户画像区域 -->
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="8">
          <el-card>
            <div slot="header">地域分布</div>
            <div id="regionChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <div slot="header">购买力分层</div>
            <div id="powerChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card>
            <div slot="header">偏好分类</div>
            <div id="prefChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 销售趋势区域 -->
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="14">
          <el-card>
            <div slot="header">
              <span>销售趋势</span>
              <el-radio-group v-model="trendPeriod" size="mini" style="float:right; margin-top: -5px;" @change="loadSalesTrend">
                <el-radio-button label="day">日</el-radio-button>
                <el-radio-button label="week">周</el-radio-button>
                <el-radio-button label="month">月</el-radio-button>
              </el-radio-group>
            </div>
            <div id="trendChart" style="height: 350px;"></div>
          </el-card>
        </el-col>
        <el-col :span="10">
          <el-card>
            <div slot="header">
              <span>销售预测</span>
              <el-button type="text" size="mini" style="float:right;" @click="showPredictionDetail = !showPredictionDetail">
                {{ showPredictionDetail ? '收起' : '评估详情' }}
              </el-button>
            </div>
            <div id="predictChart" style="height: 280px;"></div>
            <div v-if="showPredictionDetail && predictionEval" style="padding: 10px 0; border-top: 1px solid #eee;">
              <el-row>
                <el-col :span="8" style="text-align:center;">
                  <div style="font-size:24px; color: #409EFF;">{{ predictionEval.mape || '-' }}</div>
                  <div style="font-size:12px; color:#999;">MAPE(%)</div>
                </el-col>
                <el-col :span="8" style="text-align:center;">
                  <div style="font-size:24px; color: #67C23A;">{{ predictionEval.grade || '-' }}</div>
                  <div style="font-size:12px; color:#999;">准确率等级</div>
                </el-col>
                <el-col :span="8" style="text-align:center;">
                  <div style="font-size:24px; color: #E6A23C;">{{ predictionEval.testSize || '-' }}</div>
                  <div style="font-size:12px; color:#999;">测试样本数</div>
                </el-col>
              </el-row>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 异常监控 + 排行榜 -->
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="8">
          <el-card>
            <div slot="header">实时监控</div>
            <div v-if="monitor">
              <el-row :gutter="10" style="margin-bottom: 10px;">
                <el-col :span="12">
                  <div class="monitor-card" style="background:#ecf5ff;">
                    <div style="font-size:28px; color:#409EFF;">¥{{ monitor.todaySales }}</div>
                    <div style="font-size:12px; color:#666;">今日销售额</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="monitor-card" style="background:#f0f9eb;">
                    <div style="font-size:28px; color:#67C23A;">{{ monitor.todayOrders }}</div>
                    <div style="font-size:12px; color:#666;">今日订单数</div>
                  </div>
                </el-col>
              </el-row>
              <el-row :gutter="10" style="margin-bottom: 10px;">
                <el-col :span="12">
                  <div style="font-size:12px; color:#999;">日均销售额 ¥{{ monitor.avgDailySales }}</div>
                </el-col>
                <el-col :span="12">
                  <div style="font-size:12px; color:#999;">偏离 {{ monitor.deviation }}%</div>
                </el-col>
              </el-row>
              <el-alert
                :title="monitor.isAnomaly ? '⚠ 销售异常！今日销售额偏离历史均值超过2倍标准差' : '✓ 销售正常'"
                :type="monitor.isAnomaly ? 'warning' : 'success'"
                :closable="false"
                show-icon>
              </el-alert>
            </div>
            <div v-else style="text-align:center;padding:20px;color:#999;">加载中...</div>
          </el-card>
        </el-col>
        <el-col :span="16">
          <el-card>
            <div slot="header">
              <span>销售排行榜 TOP {{ rankingLimit }}</span>
              <el-radio-group v-model="rankingPeriod" size="mini" style="float:right; margin-top: -5px;" @change="loadSalesRanking">
                <el-radio-button label="">总榜</el-radio-button>
                <el-radio-button label="day">日榜</el-radio-button>
                <el-radio-button label="week">周榜</el-radio-button>
                <el-radio-button label="month">月榜</el-radio-button>
              </el-radio-group>
            </div>
            <el-table :data="ranking" stripe style="width: 100%;" size="small" max-height="250">
              <el-table-column type="index" label="#" width="50" align="center"></el-table-column>
              <el-table-column prop="goods_name" label="商品名称" min-width="120"></el-table-column>
              <el-table-column prop="goods_category" label="类别" width="100" align="center"></el-table-column>
              <el-table-column prop="total_quantity" label="销量" width="80" align="center"></el-table-column>
              <el-table-column prop="total_revenue" label="销售额" width="120" align="center">
                <template slot-scope="scope">¥{{ scope.row.total_revenue }}</template>
              </el-table-column>
              <el-table-column prop="purchase_count" label="购买次数" width="80" align="center"></el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <!-- 异常历史 -->
      <el-row :gutter="20">
        <el-col :span="24">
          <el-card>
            <div slot="header">异常检测历史</div>
            <el-table :data="anomalies" stripe size="small" v-if="anomalies.length > 0">
              <el-table-column prop="date" label="日期"></el-table-column>
              <el-table-column prop="sales" label="销售额">
                <template slot-scope="scope">¥{{ scope.row.sales }}</template>
              </el-table-column>
              <el-table-column prop="expectedAvg" label="预期均值">
                <template slot-scope="scope">¥{{ scope.row.expectedAvg }}</template>
              </el-table-column>
              <el-table-column prop="zScore" label="Z-Score"></el-table-column>
              <el-table-column prop="type" label="类型">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.type === '异常高峰' ? 'danger' : 'warning'" size="small">{{ scope.row.type }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
            <div v-else style="text-align:center;padding:20px;color:#999;">暂未检测到异常</div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      showFlag: true,
      trendPeriod: 'day',
      rankingPeriod: '',
      rankingLimit: 10,
      showPredictionDetail: false,
      regionData: [],
      powerData: [],
      prefData: [],
      trendData: [],
      predictionData: null,
      predictionEval: null,
      monitor: null,
      anomalies: [],
      ranking: [],
      refreshTimer: null
    };
  },
  created() {
    this.loadAll();
  },
  mounted() {
    this.startAutoRefresh();
  },
  beforeDestroy() {
    if (this.refreshTimer) clearInterval(this.refreshTimer);
  },
  methods: {
    loadAll() {
      this.loadUserProfiling();
      this.loadSalesTrend();
      this.loadPrediction();
      this.loadPredictionEval();
      this.loadMonitor();
      this.loadAnomalies();
      this.loadSalesRanking();
    },
    loadUserProfiling() {
      this.$http({ url: 'analytics/userProfiling', method: 'get' }).then(({data}) => {
        if (data && data.code === 0) {
          const d = data.data;
          this.regionData = d.regionDistribution || [];
          this.powerData = d.purchasingPower || [];
          this.prefData = d.preferences || [];
          this.$nextTick(() => {
            this.renderPieChart('regionChart', '地域分布', this.regionData);
            this.renderPieChart('powerChart', '购买力分层', this.powerData);
            this.renderBarChart('prefChart', '偏好分类', this.prefData);
          });
        }
      });
    },
    loadSalesTrend() {
      this.$http({ url: 'analytics/salesTrend', method: 'get', params: { period: this.trendPeriod } }).then(({data}) => {
        if (data && data.code === 0) {
          this.trendData = data.data || [];
          this.$nextTick(() => this.renderTrendChart());
        }
      });
    },
    loadPrediction() {
      this.$http({ url: 'analytics/predictSales', method: 'get', params: { days: 7 } }).then(({data}) => {
        if (data && data.code === 0) {
          this.predictionData = data.data;
          this.$nextTick(() => this.renderPredictChart());
        }
      });
    },
    loadPredictionEval() {
      this.$http({ url: 'analytics/evaluatePrediction', method: 'get' }).then(({data}) => {
        if (data && data.code === 0 && data.data && data.data.success) {
          this.predictionEval = data.data;
        }
      });
    },
    loadMonitor() {
      this.$http({ url: 'analytics/realtimeMonitor', method: 'get' }).then(({data}) => {
        if (data && data.code === 0) this.monitor = data.data;
      });
    },
    loadAnomalies() {
      this.$http({ url: 'analytics/salesAnomalies', method: 'get' }).then(({data}) => {
        if (data && data.code === 0) this.anomalies = data.data || [];
      });
    },
    loadSalesRanking() {
      this.$http({ url: 'analytics/salesRanking', method: 'get', params: { period: this.rankingPeriod, limit: this.rankingLimit } }).then(({data}) => {
        if (data && data.code === 0) this.ranking = data.data || [];
      });
    },
    startAutoRefresh() {
      this.refreshTimer = setInterval(() => {
        this.loadMonitor();
        this.loadAnomalies();
      }, 30000);
    },
    // --- ECharts 渲染 ---
    renderPieChart(elId, title, data) {
      const el = document.getElementById(elId);
      if (!el || !data.length) return;
      const chart = this.$echarts.init(el);
      chart.setOption({
        title: { text: title, left: 'center', textStyle: { fontSize: 13 } },
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        series: [{
          type: 'pie', radius: ['30%', '60%'], center: ['50%', '55%'],
          data: data,
          label: { formatter: '{b}\n{d}%', fontSize: 11 },
          emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } }
        }]
      });
    },
    renderBarChart(elId, title, data) {
      const el = document.getElementById(elId);
      if (!el || !data.length) return;
      const chart = this.$echarts.init(el);
      chart.setOption({
        title: { text: title, left: 'center', textStyle: { fontSize: 13 } },
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: data.map(d => d.name), axisLabel: { rotate: 30, fontSize: 10 } },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: data.map(d => d.value), itemStyle: { color: '#409EFF' } }],
        grid: { left: '8%', right: '4%', bottom: '20%' }
      });
    },
    renderTrendChart() {
      const el = document.getElementById('trendChart');
      if (!el || !this.trendData.length) return;
      const chart = this.$echarts.init(el);
      const periods = this.trendData.map(d => d.period);
      const sales = this.trendData.map(d => d.totalSales);
      const orders = this.trendData.map(d => d.orderCount);
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['销售额', '订单数'], top: 0 },
        xAxis: { type: 'category', data: periods, axisLabel: { rotate: 45, fontSize: 10 } },
        yAxis: [{ type: 'value', name: '销售额' }, { type: 'value', name: '订单数' }],
        series: [
          { name: '销售额', type: 'line', data: sales, smooth: true, lineStyle: { color: '#409EFF' }, itemStyle: { color: '#409EFF' } },
          { name: '订单数', type: 'line', data: orders, smooth: true, yAxisIndex: 1, lineStyle: { color: '#67C23A' }, itemStyle: { color: '#67C23A' } }
        ],
        grid: { left: '8%', right: '8%', bottom: '20%' }
      });
    },
    renderPredictChart() {
      const el = document.getElementById('predictChart');
      if (!el || !this.predictionData || !this.predictionData.success) return;
      const chart = this.$echarts.init(el);
      const historical = this.predictionData.historicalData || [];
      const predictions = this.predictionData.predictions || [];

      const hisDates = historical.map(d => d.d ? d.d.substring(5) : '');
      const hisValues = historical.map(d => d.sales || 0);
      const predDates = predictions.map(d => d.date ? d.date.substring(5) : '');
      const predValues = predictions.map(d => d.predictedValue);

      // 用虚线分隔历史和预测
      const allDates = [...hisDates, ...predDates];
      const allValues = [...hisValues, ...new Array(predictions.length).fill(null)];
      const predSeries = [...new Array(historical.length).fill(null), ...predValues];

      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['历史数据', '预测值'], top: 0 },
        xAxis: { type: 'category', data: allDates, axisLabel: { rotate: 45, fontSize: 9 } },
        yAxis: { type: 'value', name: '销售额' },
        series: [
          { name: '历史数据', type: 'line', data: allValues, smooth: true, lineStyle: { color: '#409EFF' }, itemStyle: { color: '#409EFF' } },
          { name: '预测值', type: 'line', data: predSeries, smooth: true, lineStyle: { color: '#E6A23C', type: 'dashed' }, itemStyle: { color: '#E6A23C' } }
        ],
        grid: { left: '8%', right: '4%', bottom: '20%' }
      });
    }
  }
};
</script>

<style scoped>
.monitor-card {
  padding: 10px;
  text-align: center;
  border-radius: 4px;
}
</style>
