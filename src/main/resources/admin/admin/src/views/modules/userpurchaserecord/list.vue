<template>
  <div class="main-content">
    <div v-if="showFlag">
      <div class="table-content">
        <el-table class="tables" :size="contents.tableSize" :show-header="contents.tableShowHeader"
                  :header-row-style="headerRowStyle" :header-cell-style="headerCellStyle"
                  :border="contents.tableBorder"
                  :fit="contents.tableFit"
                  :stripe="contents.tableStripe"
                  :row-style="rowStyle"
                  :cell-style="cellStyle"
                  :style="{width: '100%',fontSize:contents.tableContentFontSize,color:contents.tableContentFontColor}"
                  :data="dataList"
                  v-loading="dataListLoading"
                  @selection-change="selectionChangeHandler">
          <el-table-column label="索引" v-if="contents.tableIndex" type="index" width="50"/>
          <el-table-column :sortable="contents.tableSortable" :align="contents.tableAlign"
                           prop="goodsName"
                           header-align="center"
                           label="商品名称">
            <template slot-scope="scope">
              {{ scope.row.goodsName }}
            </template>
          </el-table-column>
          <el-table-column :sortable="contents.tableSortable" :align="contents.tableAlign"
                           prop="goodsCategory"
                           header-align="center"
                           label="商品类别">
            <template slot-scope="scope">
              {{ scope.row.goodsCategory }}
            </template>
          </el-table-column>
          <el-table-column :sortable="contents.tableSortable" :align="contents.tableAlign"
                           prop="unitPrice"
                           header-align="center"
                           label="单价">
            <template slot-scope="scope">
              {{ scope.row.unitPrice }}
            </template>
          </el-table-column>
          <el-table-column :sortable="contents.tableSortable" :align="contents.tableAlign"
                           prop="quantity"
                           header-align="center"
                           label="数量">
            <template slot-scope="scope">
              {{ scope.row.quantity }}
            </template>
          </el-table-column>
          <el-table-column :sortable="contents.tableSortable" :align="contents.tableAlign"
                           prop="totalAmount"
                           header-align="center"
                           label="总金额">
            <template slot-scope="scope">
              {{ scope.row.totalAmount }}
            </template>
          </el-table-column>
          <el-table-column :sortable="contents.tableSortable" :align="contents.tableAlign"
                           prop="purchaseTime"
                           header-align="center"
                           label="购买时间">
            <template slot-scope="scope">
              {{ scope.row.purchaseTime }}
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
            clsss="pages"
            :layout="layouts"
            @size-change="sizeChangeHandle"
            @current-change="currentChangeHandle"
            :current-page="pageIndex"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="Number(contents.pageEachNum)"
            :total="totalPage"
            :small="contents.pageStyle"
            class="pagination-content"
            :background="contents.pageBtnBG"
            :style="{textAlign:contents.pagePosition==1?'left':contents.pagePosition==2?'center':'right'}"
        ></el-pagination>
      </div>
    </div>
  </div>
</template>
<script>
export default {
  data() {
    return {
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      showFlag: true,
      contents: {
        pagePosition: "2",
        tableStripe: true,
        tableSize: "medium",
        tableSelection: true,
        tableContentFontSize: "14px",
        tableIndex: true,
        tableSortable: false,
        tableFit: true,
        pageBtnBG: false,
        tableShowHeader: true,
        tableBorder: true,
        tableAlign: "center",
        tableHeaderFontColor: "rgba(144, 147, 153, 1)",
        tableHeaderBgColor: "rgba(252, 251, 251, 1)",
        tableStripeFontColor: "rgba(8, 8, 8, 1)",
        tableStripeBgColor: "rgba(220, 224, 232, 0.25)",
        tableContentFontColor: "rgba(8, 8, 8, 1)",
        pageEachNum: 10,
        pageStyle: false,
        pageTotal: true,
        pageSizes: false,
        pagePrevNext: true,
        pagePager: true,
        pageJumper: true
      },
      layouts: ''
    };
  },
  created() {
    this.getDataList();
    this.contentPageStyleChange();
  },
  methods: {
    contentPageStyleChange() {
      let arr = []
      if (this.contents.pageTotal) arr.push('total')
      if (this.contents.pageSizes) arr.push('sizes')
      if (this.contents.pagePrevNext) {
        arr.push('prev')
        if (this.contents.pagePager) arr.push('pager')
        arr.push('next')
      }
      if (this.contents.pageJumper) arr.push('jumper')
      this.layouts = arr.join()
      this.contents.pageEachNum = 10
    },
    rowStyle({row, rowIndex}) {
      if (rowIndex % 2 == 1) {
        if (this.contents.tableStripe) {
          return {color: this.contents.tableStripeFontColor}
        }
      } else {
        return ''
      }
    },
    cellStyle({row, rowIndex}) {
      if (rowIndex % 2 == 1) {
        if (this.contents.tableStripe) {
          return {backgroundColor: this.contents.tableStripeBgColor}
        }
      } else {
        return ''
      }
    },
    headerRowStyle({row, rowIndex}) {
      return {color: this.contents.tableHeaderFontColor}
    },
    headerCellStyle({row, rowIndex}) {
      return {backgroundColor: this.contents.tableHeaderBgColor}
    },
    getDataList() {
      this.dataListLoading = true;
      this.$http({
        url: "userPurchaseRecord/page",
        method: "get",
        params: {
          page: this.pageIndex,
          limit: this.pageSize,
          sort: 'id',
          order: 'desc'
        }
      }).then(({data}) => {
        if (data && data.code === 0) {
          this.dataList = data.data.list;
          this.totalPage = data.data.total;
        } else {
          this.dataList = [];
          this.totalPage = 0;
        }
        this.dataListLoading = false;
      });
    },
    sizeChangeHandle(val) {
      this.pageSize = val;
      this.pageIndex = 1;
      this.getDataList();
    },
    currentChangeHandle(val) {
      this.pageIndex = val;
      this.getDataList();
    },
    selectionChangeHandler(val) {
      this.dataListSelections = val;
    }
  }
};
</script>
<style lang="scss" scoped>
.tables {
  & ::v-deep .el-button {
    margin: 4px;
  }
}
</style>
