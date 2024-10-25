var puzzle = require("GameBoard/Puzzle").prototype;
const Const = require("./Const").prototype;
const settings = require("./Settings").prototype;

// pages/GameBoard/GameBoard.js

let videoAd = null;

Page({

  /**
   * 页面的初始数据
   */
  data: {
    showadv: true,
    adforAsw: false,
    initMap: [],
    dataMap: [],
    styleMap: [],
    hintMap: [],
    hintCandiMap: [],
    candidate: [], //display candidates
    manualCandi: [], //user candidate
    isSolvedDone: false,
    choosingCell: [],
    highlightNum: -1,
    currentTime: 0,
    hintCounts: 0,
    showLevels: false,
    showHead: true,
    candidateMode: false,
    showCandidate: false,
    showHintPanel: false,
    hintMode: false,
    timerText: "00:00:00",
    level: "",
    hightlightNum: 0,
    hightlightCell: [],
    today: "",
    inputStack: [],
    remains: [],
    remainCandis: [false, false, false, false, false, false, false, false, false, false, false]
    //remainCandis: [true,true,true,true,true,true,true,true,true,true]
  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {
    this.prepareAdv();
    if(!isNaN(options.l)){
      //新方案 l=1,2,3,4
    }else if (options.level == null) {
      const default_level = settings.getSettings("defaultLevel");
      if(default_level &&default_level.value){
        this.data.level = Const.LIST_LEVEL[parseInt(default_level.value)];
      }else{
        this.data.level = "easy";
      }
    } else {
      this.data.level = options.level;
    }
    
    this.nowdate = puzzle.getCurrentDate();
    var today = options.today;
    if (today == null)
      today = this.nowdate;

    var tempdata = wx.getStorageSync('onGoingData');
    if (tempdata) {
      wx.showModal({
        title: '继续吗？',
        content: '检测到上次进行中的游戏\r\n选择确定继续原游戏\r\n选择取消重新开始新游戏',
        success: (res) => {
          if (res.confirm) {
            this.setData(tempdata);
            this.setData({
              showHead: true,
              showConfig: false
            });
            //puzzle.restoreFromBoard(tempdata);
            var temppuzzle = wx.getStorageSync('onGoingPuzzle');

            //console.log("temp puzzle", temppuzzle);
            puzzle.restoreFromTmp(temppuzzle);

            if (!this.data.isSolvedDone)
              this.startTimer(tempdata.timerText);

            settings.themeMode();
          } else {
            this.initialBoard(today, puzzle, false);
            wx.removeStorageSync('onGoingData'); //手动取消
          }
        }
      })
    } else {
      this.initialBoard(today, puzzle, false);
    }

    this.setHintCount(null);
  },

  initialBoard: function (today, puzzle, restart) {

    var darkmode = settings.themeMode();
    var showRulerHeadly = settings.getSettings("showRuler").value;
    puzzle.initPuzzle(today, this.data.level, restart);

    var realtoday = puzzle.getCurrentDate();
    var isRealToday = (today == realtoday);
    //console.log(today, realtoday, isRealToday);
    if (today == null)
      isRealToday = true;

    this.setData({
      initMap: puzzle.initMap,
      dataMap: puzzle.grid.toDataMap(),
      //grid:puzzle.grid,
      styleMap: puzzle.styleMap,
      dateTimeN: puzzle.dateTitle(), //datas["date"],
      errorMap: puzzle.errorMap,
      candidate: puzzle.new3DMap(), //puzzle.getAllCandidate(),
      manualCandi: puzzle.new3DMap(),
      difficulty: puzzle.getDifficulty(), //datas["difficulty"],
      isSolvedDone: puzzle.checkIsSolved(),
      hintMap: puzzle.hintMap,
      hintCandiMap: puzzle.new3DMap(),
      timerText: puzzle.elapsedTime,
      startTime: new Date(),
      highlightNum: -1,
      currentTime: 0,
      showCandidate: false,
      isRealToday: isRealToday,
      today: today,
      darkmode: darkmode,
      adforAsw: false,
      showRulerHeadly:showRulerHeadly
    });

    this.setRemainsText(puzzle.remainNumbers);

    if (!this.data.isSolvedDone)
      this.startTimer(null);
  },

  startTimer: function (timeConsumed) {

    const startTime = new Date();
    if (timeConsumed) {
      const [hours, minutes, seconds] = timeConsumed.split(':');

      startTime.setHours(startTime.getHours() - hours);
      startTime.setMinutes(startTime.getMinutes() - minutes);
      startTime.setSeconds(startTime.getSeconds() - seconds);
    }
    this.setData({
      timerRunning: true,
      startTime: startTime
    });

    // TODO
    this.data.timer = setInterval(this.timer, 1000);

  },

  stopTimer: function () {
    if (this.data.timer != null) {
      clearInterval(this.data.timer);
      this.data.timer = null;
    }
  },


  timer: function () {
    const currentTime = new Date() - this.data.startTime;
    let hours = Math.floor(currentTime / 3600000) >> 0;
    let minutes = Math.floor((currentTime / 1000 % 3600) / 60, 0) >> 0;
    let seconds = Math.floor(currentTime / 1000 % 60);

    this.setData({
      timerText: `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
    });
  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage: function () {
    var titleTxt = '这个数独有点意思，你看看？';
    this.setData({
      showHead: false
    });
    if (this.data.isSolvedDone) {
      titleTxt = "我仅用时" + this.data.timerText + "就通关了，你敢试试吗？";
    }
    //console.log('today=', this.data.today, "&level=", this.data.level);
    return {
      title: titleTxt,
      path: 'pages/gb?today=' + this.data.today + "&level=" + this.data.level
    }
  },
  /**
   * 分享到朋友圈
   */
  onShareTimeline: function () {
    var titleTxt = '这个数独有点意思，你看看？';
    if (this.data.isSolvedDone) {
      titleTxt = "我仅用时" + this.data.timerText + "就通关了，你敢试试吗？";
    }
    //console.log('onShareTimeline --> today=', this.data.today, "&level=", this.data.level);
    return {
      title: titleTxt,
      path: 'pages/gb?today=' + this.data.today + "&level=" + this.data.level
    }
  },

  cellClick: function (e) {

    this.clearStyle();
    if (this.data.isSolvedDone)
      return;

    var cellId = e.target.id.split("_");
    var x = parseInt(cellId[1]);
    var y = parseInt(cellId[2]);
    if (puzzle.isInitNum(x, y) == true) {
      //console.log('highlight: x', x, 'y', y, "number ", this.data.dataMap[x][y]);
      this.highlight(x, y, puzzle.grid.getCellValue(x, y));
      this.data.choosingCell = [];
      this.data.highlightNum = puzzle.grid.getCellValue(x, y);
      //console.log("setting hightlight init: ", this.data.highlightNum);
      this.setData({
        remainCandis: []
      });
      return;
    } else if (puzzle.grid.getCellValue(x, y) > 0) {
      var value = puzzle.grid.getCellValue(x, y);
      this.highlight(x, y, value);
      this.data.highlightNum = value;
      //console.log("setting hightlight data: ", this.data.highlightNum);
    } else {
      //blank cell, show candi number button
      //thisCandi = puzzle.candidate[x][y];
    }

    this.data.styleMap[x][y] = Const.STYLE.choosingCell;
    this.setData({
      choosingCell: [x, y],
      styleMap: this.data.styleMap,
      //remainCandis: puzzle.grid.cells[x][y].potentialValues
      remainCandis: this.data.candidate[x][y]
    });
  },

  highlight: function (x, y, num) {
    //if (this.data.highlightNum == num) {
    if (this.highlightNum > 0 && this.data.hightlightCell[0] == x && this.data.hightlightCell[1]) {
      num = -1;
    }
    var highlights = puzzle.highlightMap;
    //var dataMap = this.data.dataMap;
    //this.data.grid.getCellValue(x,y)
    for (let i = 0; i < 9; i++)
      for (let j = 0; j < 9; j++) {
        if (puzzle.grid.getCellValue(i, j) == num) {
          highlights[i][j] = true;
        } else {
          highlights[i][j] = false;
        }
      }
    this.setData({
      highlight: highlights,
      highlightNum: num,
      hightlightCell: [x, y]
    });
  },

  emptyAreaClick: function (e) {

    this.highlight(0, 0, -1);
    this.setData({
      showConfig: false
    });

    if (this.data.choosingCell.length < 2)
      return;
    var newMap = this.data.styleMap;
    newMap[this.data.choosingCell[0]][this.data.choosingCell[1]] = Const.STYLE.normalCell;

    this.data.choosingCell = [];
    this.setData({
      styleMap: newMap,
      showLevels: false,
      showConfig: false
    });
  },

  clearStyle: function () {
    this.setData({
      styleMap: puzzle.resetStyle(this.data.initMap, 0)
    });
  },

  inputNum: function (e) {
    if (this.data.isSolvedDone || this.data.choosingCell.length < 2) {
      return;
    }
    var number = parseInt(e.target.dataset.num);
    this.setNum(number, this.data.choosingCell[0], this.data.choosingCell[1]);

  },


  setNum: function (numToBeInput, x, y) {
    if (numToBeInput == 0 && puzzle.grid.getCellValue(x, y) == 0) {
      this.eraseCandidate(x, y);
      return;
    }
    //var newMap = puzzle.dataMap;
    //newMap[x][y] = numToBeInput;
    var olderNumber = puzzle.grid.getCellValue(x, y);
    var grid = puzzle.inputNumber(numToBeInput, x, y);
    //this.grid = grid;
    //var style = puzzle.checkValidByNumber(x, y, numToBeInput);
    puzzle.checkFullyValid();
    this.setData({
      errorMap: puzzle.errorMap,
      highlightNum: numToBeInput,
      dataMap: grid.toDataMap()
    });


    puzzle.autoBuildRemains();
    this.setRemainsText(puzzle.remainNumbers);

    if (this.data.showCandidate) {
      if (numToBeInput > 0)
        puzzle.freshRelevantCellsCandiate(x, y, numToBeInput);
      else
        puzzle.autoBuildAllCandidate();
      this.setData({
        candidate: puzzle.getAllCandidate(),
      });
    } else {
      this.freshManualRelevantCellsCandiate(x, y, numToBeInput, olderNumber);
    }

    this.pushBackStep(x, y, numToBeInput);
    this.checkIfSolved();

  },

  freshManualRelevantCellsCandiate(x, y, numToBeInput, olderNumber) {
    //console.log("freshing: ", x, y, numToBeInput, olderNumber);
    var manual = this.data.manualCandi;

    for (var regionType of Const.ALL_REGION_TYPES) {
      var region = puzzle.grid.getRegionAt(regionType, x, y);
      for (var i = 0; i < 9; i++) {
        var other = region.getCell(i);
        let ix = other.x;
        let iy = other.y;
        if (numToBeInput > 0) {
          manual[ix][iy][numToBeInput] = false;
        } else {
          if (puzzle.handyCandi[ix][iy][0] == true || puzzle.handyCandi[ix][iy][olderNumber] == true) {
            if (this.checkNumberVali(ix, iy, olderNumber)) {
              manual[ix][iy][olderNumber] = true;
            }else{
              //console.log(ix,iy, "is not valid for ", olderNumber);
            }
          }
        }
      }
    } // for for
    this.setData({
      manualCandi: manual,
      candidate: manual
    })
  },

  checkNumberVali(x, y, number) {
    for (var regionType of Const.ALL_REGION_TYPES) {
      var region = puzzle.grid.getRegionAt(regionType, x, y);
      for (var i = 0; i < 9; i++) {
        var other = region.getCell(i);
        if(other.x == x && other.y == y)
          continue;
        if (other.value == number){
          //console.log("冲突：(",other.x,",",other.y,")", regionType);
          return false;
        }
      }
    }
    //console.log("[", x, ",", y, "]:", number, "is available");
    return true;
  },

  eraseCandidate(x, y) {
    let candi = [];
    if (this.data.showCandidate) {
      candi = this.data.candidate;
    } else {
      candi = this.data.manualCandi;
    }
    candi[x][y] = [false, false, false, false, false, false, false, false, false, false];
    this.setData({
      candidate: candi
    })
    return;
  },

  checkIfSolved() {
    var isSolvedDone = puzzle.checkIsSolved();

    if (isSolvedDone) {
      this.stopTimer();
      this.setData({
        timerRunning: false,
        isSolvedDone: isSolvedDone,
        showHead: true
      });

      puzzle.saveSolved(this.data.timerText);

      //finished
      wx.removeStorageSync('onGoingData');
      //console.log("removing temp board.", wx.getStorageSync('onGoingData'));

      this.showSuccessMsg();

    } else {
      wx.setStorageSync('onGoingData', this.data);
      wx.setStorageSync('onGoingPuzzle', puzzle);
    }
  },

  pushBackStep(x, y, number) {
    if (number > 0) {
      this.data.inputStack.push([x, y, number]);
    }
  },
  backstep: function () {
    if (this.data.isSolvedDone) {
      return;
    }
    var last = this.data.inputStack.pop();
    if (last) {
      var x = last[0];
      var y = last[1]

      this.clearStyle();
      this.data.styleMap[x][y] = Const.STYLE.choosingCell;
      this.setData({
        choosingCell: [x, y],
        styleMap: this.data.styleMap
      });

      this.setNum(0, last[0], last[1]);
    }
  },

  restart: function () {
    wx.showModal({
      title: '确定重新开始？',
      content: '清空所有数字并重新开始吗？',
      success: (res) => {
        if (res.confirm) {
          this.initialBoard(this.data.today, puzzle, true);
          this.setData({
            isSolvedDone: false
          })
          console.log("restarted");
        }
      }
    })

  },

  showLevels: function (e) {
    var to = e.target.dataset.to;
    if (to) {
      wx.redirectTo({
        url: '/pages/GameBoard/Daily'
      });
      return;
    }
    this.setData({
      showLevels: !this.data.showLevels
    })
  },
  hideLevels: function (e) {
    this.setData({
      showLevels: false
    })
  },

  pencil: function () {
    this.setData({
      candidateMode: !this.data.candidateMode
    })
  },

  inputCandidateNum: function (e) {
    if (this.data.isSolvedDone || this.data.choosingCell.length < 2) {
      return;
    }
    var candidateNum = e.target.dataset.num;
    var x = this.data.choosingCell[0];
    var y = this.data.choosingCell[1];

    var manual = this.data.manualCandi;
    this.data.manualCandi[x][y][0] = true; //is manually altered.
    if (this.data.showCandidate) {

      var autoCandi = puzzle.getAllCandidate();
      manual[x][y] = settings.clone(autoCandi[x][y]);

      this.setCandidateNum(x, y, candidateNum);

      var isTrue = this.data.manualCandi[x][y][candidateNum];
      puzzle.setCandidateNumIsTrue(x, y, candidateNum, isTrue);
      this.setData({
        candidate: puzzle.getAllCandidate(),
        manualCandi: manual,
        //candidate: manual,
        remainCandis: puzzle.candidate[x][y]
        //remainCandis: manual[x][y]
      });
    } else {

      manual[x][y] = this.setCandidateNum(x, y, candidateNum);
      var isTrue = this.data.manualCandi[x][y][candidateNum];

      puzzle.setCandidateNumIsTrue(x, y, candidateNum, isTrue);
      this.setData({
        //candidate: puzzle.getAllCandidate(),
        candidate: manual,
        //remainCandis: puzzle.candidate[x][y]
        remainCandis: manual[x][y]

      });
    }
  },

  setCandidateNum: function (x, y, candidateNum) {
    var cellCandi = this.data.manualCandi[x][y];

    if (cellCandi[candidateNum]) {
      //消除
      cellCandi[candidateNum] = false;
    } else {
      //填入
      cellCandi[candidateNum] = true;
    }
    // 手工单个修改
    cellCandi[0] = true;

    return cellCandi;
  },


  doHit: function () {
    //this.showMsg('建设中', '提示功能很快就会上线', false);
    this.setData({
      showHintPanel: !this.data.showHintPanel,
      showRuler: true
    });
  },

  showMsg: function (tt, con, cancel) {
    return wx.showModal({
      title: tt,
      content: con,
      showCancel: cancel
    })
  },

  buildCandi: function () {
    if (this.data.isSolvedDone) {
      return;
    }
    var remainCandis = [];
    var puzzleCandi = puzzle.getAllCandidate();

    var cc = this.data.choosingCell;
    if (cc && cc.length > 1) {
      //console.log(cc);
      if (this.data.showCandidate) {
        remainCandis = this.data.manualCandi[cc[0]][cc[1]];
      } else {
        remainCandis = puzzleCandi[cc[0]][cc[1]];
      }
    }

    if (this.data.showCandidate) {
      this.setData({
        showCandidate: false,
        candidate: this.data.manualCandi,
        remainCandis: remainCandis
      });
      return;
    }

    puzzle.autoBuildAllCandidate();
    this.setData({
      //manualCandi: JSON.parse(JSON.stringify(puzzle.getAllCandidate())),
      candidate: puzzle.getAllCandidate(),
      showCandidate: true,
      remainCandis: remainCandis
    })
  },

  toConfig: function () {
    this.setData({
      showConfig: !this.data.showConfig
    });
  },

  hidehead: function () {
    this.setData({
      showHead: !this.data.showHead,
      showConfig: false
    });
  },

  hideruler() {
    this.setData({
      showRulerHeadly: !this.data.showRulerHeadly,
      showConfig: false
    });
  },

  reviewHead: function () {
    this.setData({
      showHead: true
    });

    //TODO remove
    this.setHintCount({
      cnt: 5
    });
  },

  setRemainsText: function (rn) {
    this.setData({
      remainNumbers: rn
    });
    var remains = [];
    for (var i = 1; i < 10; i++) {
      var line1 = "";
      var line2 = "";
      if (rn[i] > 4) {
        line1 = '....';
        for (var j = 0; j < rn[i] - 4; j++)
          line2 += '.';
      } else {
        for (var j = 0; j < rn[i]; j++)
          line1 += '.';
      }
      remains[i] = [line1, line2];
    }
    this.setData({
      remains: remains
    })
  },

  clearHintStyle() {
    var hintMap = this.data.hintMap;

    for (var i = 0; i < hintMap.length; i++)
      for (var j = 0; j < hintMap[i].length; j++)
        hintMap[i][j] = '';


    this.setData({
      hintMap: puzzle.hintMap,
      hintCandiMap: puzzle.new3DMap()
    });

    //console.log("clear", this.data.hintMap);
  },

  //hint button clicked.
  hitMe() {

    if (this.data.isSolvedDone) {
      return;
    }

    if (!this.hasHintCount()) {
      //this.showMsg("没有额度了", "今天的提示已经用完了\r\n自己再试试吧", false);
      this.goAdvForHint();
      return;
    }

    if (!this.data.showCandidate) {
      puzzle.autoBuildAllCandidate();
    }
    this.clearStyle();
    var err = puzzle.checkIfErrorAlready();
    if (err) {
      console.log(err);
      this.setData({
        hint: err,
        hintMode: true,
        alreadyErr: '',
        unapplyHintText: '我再看看'
      });
      this.currentHint = err;
      return;
    }

    // hit me
    var hint = puzzle.getHint();
    //console.log("hint got: ", hint);
    if (hint) {
      this.highlightHint(hint);
      //if (!hint.highlightPotentials) {
      if (hint.name == Const.HINT.HIDDEN_SINGLE || hint.name == Const.HINT.NAKED_SINGLE) {
        //direct hint
        this.setData({
          hint: {
            name: hint.name,
            region: hint.region.toString(),
            cells: hint.cells.toString(),
            value: hint.values,
            title: hint.chineseName
          },
          hintMode: true,
          showRuler: true
        });
      } else if (hint.name == Const.HINT.XYWING) {
        this.consumeHint();
        this.currentHint = hint;
        var xyCandi = [];
        for (var i = 1; i <= 9; i++) {
          if (hint.xyCell.potentialValues[i])
            xyCandi.push(i);
        }
        var victims = [];
        hint.removeablePotential.forEach(function (value, key) {
          victims.push(key.toString());
        })
        this.setData({
          hint: {
            name: hint.name,
            xyCandi: xyCandi,
            xyCell: hint.xyCell.toString(),
            yzCell: hint.yzCell.toString(),
            xzCell: hint.xzCell.toString(),
            zValue: hint.zValue,
            victims: victims,
          },
          hintMode: true,
          showRuler: true,
          showCandidate: true,
          candidate: puzzle.getAllCandidate(),
          highlightNum: 0
        });
      } else {
        //indirect hint
        this.setData({
          hint: {
            name: hint.name,
            region: hint.region.toString(),
            region2: hint.region2.toString(),
            cells: hint.cells.toString(),
            value: hint.values,
            title: hint.chineseName
          },
          hintMode: true,
          showRuler: true,
          showCandidate: true,
          candidate: puzzle.getAllCandidate(),
          highlightNum: 0
        });
      }
      this.currentHint = hint;
      this.consumeHint();
    } else {
      //no hint
      console.log("set no hint");
      this.setData({
        hint: {
          name: 'no_hint',
          title: '没有提示'
        },
        hintMode: true
      });
    }
  },

  highlightHint(hint) {
    var cell = hint.cells;
    var region = hint.region;

    //console.log(hint);
    //console.log(region);
    //if (!hint.highlightPotentials) { //direct hint
    if (hint.name == Const.HINT.HIDDEN_SINGLE || hint.name == Const.HINT.NAKED_SINGLE) {

      this.highlightRegion(region);
      this.highlightCell(cell, region);
      this.highlight(cell.x, cell.y, hint.values);
    } else if (hint.name == Const.HINT.LOCKING) {
      //indirect hint
      this.highlightRegion(hint.region);
      this.highlightRegion(hint.region2);
      this.highlightCells(hint.cells);
      this.highlightCandi(hint.highlightPotentials, hint.removeablePotential);
      //this.highlightRemovingCandi();
    } else if (hint.name == Const.HINT.HIDDEN_PAIR || hint.name == Const.HINT.NAKED_PAIR || hint.name == Const.HINT.NAKED_SET || hint.name == Const.HINT.HIDDEN_SET) {
      this.highlightRegion(hint.region);
      this.highlightCells(hint.cells);
      this.highlightCandiSet(hint.highlightPotentials, hint.removeablePotential);
      //this.highlightRemovingCandi();
    } else if (hint.name == Const.HINT.XYWING) {
      this.highlightCells([hint.xyCell, hint.xzCell, hint.yzCell]);
      this.highlightXYCandi(hint);
    } else if (hint.name == Const.HINT.XWING || hint.name == Const.HINT.Swordfish) {
      this.highlightCells(hint.cells);
      this.highlightCandi(hint.highlightPotentials, hint.removeablePotential);
      this.highlightRegions(hint.region);
    }

    //this.setData({ })
    console.log("indirect hint", hint);
  },

  highlightRegion(region) {
    var regionType = region.regionType;
    if (regionType == Const.REGION_TYPE.Block) {
      this.highlightBlock(region.hNum, region.vNum);
    } else if (regionType == Const.REGION_TYPE.Row) {
      this.highlightRow(region.rowNum);
    } else if (regionType == Const.REGION_TYPE.Column) {
      this.highlightColumn(region.colNum);
    }
  },

  highlightRegions(regions) {
    //regions.forEach(function (region) 
    for (let region of regions) {
      this.highlightRegion(region);
    }
  },

  highlightCells(cells) {
    var hintStyle = this.data.hintMap;
    for (var cell of cells) {
      hintStyle[cell.x][cell.y] += ' hint-cell-target';
    }
    this.setData({
      hintMap: hintStyle
    })
  },

  highlightCandiSet(shing, removing) {
    var hm = this.data.hintCandiMap;
    var candi = this.data.candidate;
    shing.forEach(function (values, cell) {
      values.forEach(function (value, key) {
        if (candi[cell.x][cell.y][key])
          if (hm[cell.x][cell.y][key])
            hm[cell.x][cell.y][key] += ' hint-candi-highlight';
          //not sure if wrong
          else
            hm[cell.x][cell.y][key] = ' hint-candi-highlight';
      })
    });

    removing.forEach(function (values, cell) {
      values.forEach(function (value) {
        if (hm[cell.x][cell.y][value])
          hm[cell.x][cell.y][value] += ' hint-candi-removing';
        //not sure if wrong
        else
          hm[cell.x][cell.y][value] = ' hint-candi-removing';
      })
    });

    this.setData({
      hintCandiMap: hm
    })
  },

  highlightCandi(shing, removing) {
    var hm = this.data.hintCandiMap;
    shing.forEach(function (value, cell) {
      if (hm[cell.x][cell.y][value])
        //hm[cell.x][cell.y][value] += ' hint-cell-target';
        // not sure if wrong
        hm[cell.x][cell.y][value] += ' hint-candi-highlight';

      else
        hm[cell.x][cell.y][value] = ' hint-candi-highlight';
    });

    removing.forEach(function (value, cell) {
      if (hm[cell.x][cell.y][value])
        //hm[cell.x][cell.y][value] += ' hint-cell-target';
        // not sure if wrong
        hm[cell.x][cell.y][value] += ' hint-candi-removing';
      else
        hm[cell.x][cell.y][value] = ' hint-candi-removing';
    });

    this.setData({
      hintCandiMap: hm
    })
  },

  highlightCell(cell, region) {
    var hintStyle = this.data.hintMap;
    if (region.regionType != Const.REGION_TYPE.Cell) {
      for (let i = 0; i < 9; i++) {
        var c = region.getCell(i)
        if (c.x == cell.x && c.y == cell.y) {
          //console.log("same cell");
        } else if (puzzle.grid.getCellValue(c.x, c.y) == 0) {
          hintStyle[c.x][c.y] += ' hint-cell-unavailable';
        }
      }
    }

    hintStyle[cell.x][cell.y] += ' hint-cell-target';
    this.setData({
      hintMap: hintStyle
    })
  },

  highlightXYCandi(hint) {
    var hm = this.data.hintCandiMap;

    var xyCell = hint.xyCell;
    var yzCell = hint.yzCell;
    var xzCell = hint.xzCell;
    var zValue = hint.zValue;

    for (var i = 1; i <= 9; i++) {
      if (xyCell.potentialValues[i]) {
        hm[xyCell.x][xyCell.y][i] = ' hint-candi-highlight';
      }
      if (yzCell.potentialValues[i]) {
        if (i == zValue) {
          hm[yzCell.x][yzCell.y][i] = ' hint-candi-notice';
        } else {
          hm[yzCell.x][yzCell.y][i] = ' hint-candi-highlight';
        }
      }
      if (xzCell.potentialValues[i]) {
        if (i == zValue) {
          hm[xzCell.x][xzCell.y][i] = ' hint-candi-notice';
        } else {
          hm[xzCell.x][xzCell.y][i] = ' hint-candi-highlight';
        }
      }
    }

    hint.removeablePotential.forEach(function (value, cell) {
      if (hm[cell.x][cell.y][value])
        hm[cell.x][cell.y][value] += ' hint-candi-removing';
      else
        hm[cell.x][cell.y][value] = ' hint-candi-removing';
    });

    this.setData({
      hintCandiMap: hm
    })
  },

  applyHint() {
    if (!this.currentHint) {
      this.setData({
        //dataMap: puzzle.grid.toDataMap(),
        hintMode: false,
        showRuler: false,
      });
      return;
    }
    var hint = this.currentHint;

    this.clearHintStyle();
    this.setData({
      hintMode: false,
      showRuler: false,
    });

    //if (!hint.highlightPotentials) {
    if (hint.name == Const.HINT.HIDDEN_SINGLE || hint.name == Const.HINT.NAKED_SINGLE) {
      //direct hint
      var x = this.currentHint.cells.x;
      var y = this.currentHint.cells.y;
      var number = this.currentHint.values;
      this.setNum(number, x, y);
      if (!this.data.showCandidate) {
        this.setData({
          candidate: this.data.manualCandi
        })
      }
    } else {
      //indirect hint
      var removing = hint.removeablePotential;

      removing.forEach(function (value, cell) {
        puzzle.removePotentialValues(cell, value);
      });

      this.setData({
        candidate: puzzle.getAllCandidate()
      })
    }

  },

  applyHint_back() {
    //this.currentHint.apply();
    //only direct hit 
    //only direct hint
    var x = this.currentHint.cells.x;
    var y = this.currentHint.cells.y;
    var number = this.currentHint.values;

    this.pushBackStep(x, y, number);
    this.clearHintStyle();
    //puzzle.autoBuildAllCandidate();

    this.setRemainsText(puzzle.remainNumbers);
    if (this.data.showCandidate) {
      this.setData({
        candidate: puzzle.getAllCandidate(),
      });
    }
    //have to check solved.
    this.setData({
      dataMap: puzzle.grid.toDataMap(),
      hintMode: false,
      showRuler: false,
    });

    this.checkIfSolved();
  },

  unapplyHint() {
    this.setData({
      hintMode: false,
      showRuler: false
    });

    this.clearHintStyle();
  },

  tellMeErr() {
    // todo tellme err
    this.clearStyle();
    var err = this.currentHint;
    var text = err.title + ":" + err.cell.toString();
    //highlight Cell
    var hintStyle = this.data.hintMap;
    hintStyle[err.x][err.y] += ' hint-cell-target';
    this.setData({
      hintMap: hintStyle,
      alreadyErr: text,
      showRuler: true,
      unapplyHintText: '知道了'
    });
  },

  highlightColumn(number) {
    var cellStyle = this.data.hintMap;
    console.log("shinning col:", number, cellStyle);

    for (var i = 0; i < 9; i++) {
      if (cellStyle[i][number])
        cellStyle[i][number] += ' ' + Const.SHING_COLUMN_STYLE[i];
      else
        cellStyle[i][number] = Const.SHING_COLUMN_STYLE[i];
    }

    //rowSytle[number] = 'shing-row';
    this.setData({
      hintMap: cellStyle
    })
  },

  highlightRow(number) {
    var cellStyle = this.data.hintMap;
    console.log("shinning row:", number, cellStyle);

    for (var i = 0; i < 9; i++) {
      if (cellStyle[number][i])
        cellStyle[number][i] += ' ' + Const.SHING_ROW_STYLE[i];
      else
        cellStyle[number][i] = Const.SHING_ROW_STYLE[i];
    }

    //rowSytle[number] = 'shing-row';
    this.setData({
      hintMap: cellStyle
    })
  },

  highlightBlock(x, y) {

    var cellStyle = this.data.hintMap;
    const vNum = x;
    const hNum = y;

    for (var i = 0; i < 3; i++)
      for (var j = 0; j < 3; j++) {
        if (cellStyle[hNum * 3 + i][vNum * 3 + j]) {
          cellStyle[hNum * 3 + i][vNum * 3 + j] += ' ' + Const.SHING_BLOCK_STYLE[i * 3 + j];
        } else {
          cellStyle[hNum * 3 + i][vNum * 3 + j] = Const.SHING_BLOCK_STYLE[i * 3 + j];
        }
      }
    this.setData({
      hintMap: cellStyle
    });
  },

  consumeHint() {
    var hc = wx.getStorageSync('hintCounts');

    if (hc) {
      //TODO
      hc.cnt--;
      this.setHintCount(hc);
    }
  },

  setHintCount(hc) {
    if (!hc)
      hc = wx.getStorageSync('hintCounts');
    //console.log(hc);
    if (!hc || hc.date != this.nowdate) {
      hc = {
        date: this.nowdate,
        cnt: Const.MAX_HINT_CNT
      };
    }
    this.setData({
      hintCounts: hc.cnt
    });
    wx.setStorageSync('hintCounts', hc);
  },

  hasHintCount() {
    var hc = wx.getStorageSync('hintCounts');

    if (!hc) {
      hc = {};
    }
    //console.log(hc); 
    if (hc.cnt > 0) {
      return true;
    }

    return false;
  },

  prepareAdv() {

    // 在页面onLoad回调事件中创建激励视频广告实例
    if (wx.createRewardedVideoAd) {
      videoAd = wx.createRewardedVideoAd({
        adUnitId: 'adunit-7eada1084116f1e9'
      })
      videoAd.onLoad(() => {})
      videoAd.onError((err) => {
        console.error('激励视频光告加载失败', err)
      })
      videoAd.onClose(res => {
        // 用户点击了【关闭广告】按钮
        if (res && res.isEnded) {

          console.log("adv end rewardly.");
          if (this.data.adforAsw) {

            this.ad4answer();
          } else {
            var hc = wx.getStorageSync('hintCounts');

            if (hc) {
              hc.cnt += 3;
              this.setHintCount(hc);
            }
          }
        } else {
          // 播放中途退出，不下发游戏奖励
          console.log("adv end manully.");
        }
      });
    }
  },

  goAdv() {
    // 用户触发广告后，显示激励视频广告
    if (videoAd) {
      videoAd.show().catch(() => {
        // 失败重试
        videoAd.load()
          .then(() => videoAd.show())
          .catch(err => {
            console.error('激励视频 广告显示失败', err)
          })
      })
    }
  },

  setTheme() {
    // var theme = wx.getStorageSync('settings')['darkmode'];
     var darkmode = !this.data.darkmode;
    // var darkmode = theme.value;
      
     this.setData({
       darkmode: darkmode,
       showConfig:false
     });
     if(darkmode){
       wx.setNavigationBarColor({
         frontColor: '#ffffff',
         backgroundColor: '#111111' // 要设置的导航栏背景颜色
       });
     }else{
       wx.setNavigationBarColor({
         frontColor: '#000000',
         backgroundColor: '#FFFFFF' // 要设置的导航栏背景颜色
       });
     }

     settings.putSettings('darkmode', darkmode);
   },

  goAdvForHint() {
    this.setData({
      adforAsw: false
    });
    wx.showModal({
      title: '今天的提示额度已用完',
      content: '要看个广告增加提示吗？\r\n感谢您的支持!\r\n点击确定播放广告',
      success: (res) => {
        if (res.confirm)
          this.goAdv();
      }
    })
  },

  getAnswer() {
    wx.showModal({
      title: '直接显示全部答案？',
      content: '看个广告换取全部答案吗？\r\n感谢您的支持!\r\n点击确定播放广告',
      success: (res) => {
        if (res.confirm) {
          this.setData({
            adforAsw: true
          });
          this.goAdv();
        }
      }
    })
  },

  closeadv() {
    this.setData({
      showadv: false
    });
  },
  ad4answer() {
    console.log("adv for answer ");

    puzzle.initPuzzleAnswer(this.data.today, this.data.level);

    this.setData({
      initMap: puzzle.initMap,
      dataMap: puzzle.grid.toDataMap(),
      //grid:puzzle.grid,
      styleMap: puzzle.styleMap,
      dateTimeN: puzzle.datas["date"],
      errorMap: puzzle.errorMap,
      difficulty: puzzle.datas["difficulty"],
      isSolvedDone: puzzle.checkIsSolved(),
      hintMap: puzzle.hintMap,
      hintCandiMap: puzzle.new3DMap(),
      timerText: puzzle.elapsedTime,
      highlightNum: -1,
      adforAsw: false
    });

    this.setRemainsText(puzzle.remainNumbers);

  },

  showSuccessMsg() {
    const rand = Math.floor(Math.random() * 7);
    const successText = Const.SUCCESS_TEXT[rand];
    this.showMsg("恭喜！成功！", "完成！仅用时:" + this.data.timerText + successText, false);
  }
})