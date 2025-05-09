package jp.co.mayekawa.labor.base;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import jp.co.mayekawa.labor.common.CommonUtils;
import jp.co.mayekawa.labor.common.MykConfigKey;
import jp.co.mayekawa.labor.context.LaborContext;
import jp.co.mayekawa.labor.context.LaborContext.Index.Col;
import jp.co.mayekawa.labor.context.LaborContext.Index.Row;
import jp.co.mayekawa.labor.exception.IncorrProjectException;
import jp.co.mayekawa.labor.exception.LaborException;
import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;
import jp.co.mayekawa.labor.mapper.master.TConstOrdMapper;
import jp.co.mayekawa.labor.model.labor.MykBatchResultDetail;
import jp.co.mayekawa.labor.model.labor.RumSyu;
import jp.co.mayekawa.labor.model.master.TConstOrd;

/**
 * 既定労務費集計表読込Tasklet。
 */
public abstract class BaseLaborTasklet implements Tasklet {

	/**
	 * 工事受注データVIEWMapper。
	 */
	@Autowired
	public TConstOrdMapper tConstOrdMapper;

	/**
	 * 労務費集計表Context。
	 */
	@Autowired
	public LaborContext laborCx;

	/**
	 * バックアップディレクトリに追加する日付ディレクトリ
	 */
	private String bakDirDate;

	/**
	 * 実行年
	 */
	@Value("#{jobParameters['param.execyear']}")
	protected Integer execyear;

	/**
	 * 実行月
	 */
	@Value("#{jobParameters['param.execmonth']}")
	protected Integer execmonth;

	/**
	 * 実行パス
	 */
	@Value("#{jobParameters['param.execpath']}")
	protected String execpath;

	/**
	 * ログマップ
	 */
	private Map<String, Map<String, List<MykBatchResultDetail>>> batchLogs = new TreeMap<>();

	/**
	 * 読込対象ファイル
	 */
	private File file;

    /**
     * 担当者コード
     */
    private String tanCd;

	/**
	 * 工事受注データViewのマッピング
	 */
	protected Map<String, TConstOrd> kojJcuDataViewMap;

	/**
	 * Job実行ID
	 */
	protected long jobExecutionId;

	/**
	 * ロガー取得処理。
	 * 
	 * @return ロガー
	 */
	protected abstract Logger getLogger();

	/**
	 * 設定値取得処理。
	 * 
	 * @param key 設定キー
	 * @return 設定値
	 */
	protected abstract String getConfigValue(String key);

	/**
	 * 労務費集計Mapper取得処理。
	 * 
	 * @return 労務費集計Mapper
	 */
	protected abstract RumSyuMapperImpl getRumSyuMapper();

	/**
	 * バッチ結果詳細Mapper取得処理。
	 * 
	 * @return バッチ結果詳細Mapper
	 */
	protected abstract BatchResultDetailMapperImpl getBatchResultDetailMapper();

	/**
	 * プロジェクト情報設定処理。
	 * 
	 * @param rumSyu 労務集計
	 * @param kojJcuDataViewMap 工事受注データViewのマッピング
	 * @return 労務集計
	 * @throws IncorrProjectException プロジェクト情報が正しくない場合
	 */
	protected abstract RumSyu setRumSyuPrjInfo(RumSyu rumSyu, Map<String, TConstOrd> kojJcuDataViewMap) throws IncorrProjectException;

	/**
	 * 入力情報相関チェック処理。
	 * 
	 * @param rumSyu 労務集計
	 * @param kojJcuDataViewMap 工事受注データViewのマッピング
	 * @return 労務集計
	 * @throws IncorrProjectException プロジェクト情報が正しくない場合
	 */
	protected abstract void checkInputCorrelation(RumSyu rumSyu) throws IncorrProjectException;

    /**
     * バッチ結果詳細メッセージ設定処理。
     * 
     * @param mykBatchResultDetail バッチ結果詳細
     */
    private void setDetailMessage(MykBatchResultDetail mykBatchResultDetail) {
        String parent = this.file.getParent();
        String file = this.file.getName();
        if (this.batchLogs == null) {
            this.batchLogs = new TreeMap<>();
        }
        if (!this.batchLogs.containsKey(parent)) {
            batchLogs.put(parent, new TreeMap<>());
        }
        Map<String, List<MykBatchResultDetail>> map = batchLogs.get(parent);
        if (!map.containsKey(file)) {
            map.put(file, new ArrayList<>());
        }
        if (!StringUtils.isEmpty(this.tanCd)) {
            // 担当者コードが読み込めていた場合は、担当者コードも設定
            mykBatchResultDetail.setTanCd(this.tanCd);
        }
        map.get(file).add(mykBatchResultDetail);
    }

    /**
     * 完了ログ設定処理。
     * 
     * @param count 登録件数
     * @param deleteCount 削除件数
     */
    private void setCompleteLog(int count, int deleteCount) {
        MykBatchResultDetail detail = new MykBatchResultDetail();
        detail.setMessageType(deleteCount == 0 ? MykBatchResultDetail.TYPE_INFO :  MykBatchResultDetail.TYPE_WARN);
        detail.setMessage(deleteCount == 0 ? "登録完了" : "労務情報が上書きされています。確認してください。");
        detail.setDataCount(count);
        this.setDetailMessage(detail);
    }

	/**
	 * エラーログ設定処理。
	 * 
	 * @param message ログ情報
	 */
	protected void setErrorLogs(String message) {
		MykBatchResultDetail detail = new MykBatchResultDetail();
		detail.setMessageType(MykBatchResultDetail.TYPE_ERROR);
		detail.setMessage(message);
		this.setDetailMessage(detail);
	}

	/**
	 * ファイル情報設定処理。
	 * 
	 * @param file ファイル情報
	 */
	private void setFileInfo(File file) {

		this.file = file;

		String parent = file.getParent();
		String fileName = file.getName();
		if (this.batchLogs == null) {
			this.batchLogs = new TreeMap<>();
		}
		if (!this.batchLogs.containsKey(parent)) {
			batchLogs.put(parent, new TreeMap<>());
		}
		Map<String, List<MykBatchResultDetail>> map = batchLogs.get(parent);
		if (!map.containsKey(fileName)) {
			map.put(fileName, new ArrayList<>());
		}
	}

	/**
	 * ファイル取得処理。
	 * 
	 * @return ファイル
	 */
	protected File getFile() {
		return this.file;
	}

	/**
	 * セル情報を数値で取得する。
	 * 
	 * @param cell セル
	 * @return セル値（小数）
	 */
	protected Double getDoubleValue(Cell cell) {

		if (cell == null) {
			// セルがNULLなら、NULLとする。
			return null;
		}

		Double ret = 0.0;

		switch (cell.getCellType()) {
		case NUMERIC:
			ret = cell.getNumericCellValue();
			break;
		case STRING:
			String cellValue = StringUtils.strip(cell.getStringCellValue());
			if (CommonUtils.isNumeric(cellValue)) {
				ret = Double.valueOf(cellValue);
			}
			break;
		default:
			ret = cell.getNumericCellValue();
			break;
		}

		return ret;
	}

	/**
	 * セル情報を数値で取得する。
	 * 
	 * @param cell セル
	 * @return セル値（整数）
	 */
	protected Integer getIntValue(Cell cell) {

		if (cell == null) {
			// セルがNULLなら、NULLとする。
			return null;
		}

		Integer ret = 0;

		switch (cell.getCellType()) {
		case NUMERIC:
			ret = (int) cell.getNumericCellValue();
			break;
		case STRING:
			String cellValue = StringUtils.strip(cell.getStringCellValue());
			if (CommonUtils.isNumeric(cellValue)) {
				ret = Integer.parseInt(cellValue);
			}
			break;
		default:
		    ret = (int) cell.getNumericCellValue();
			break;
		}

		return ret;
	}

	private Integer getDayBySerial(Cell cell) {
		return this.getIntValue(cell);
	}

	/**
	 * セル情報を文字列で取得する。
	 * 
	 * @param cell セル
	 * @return セル値（文字列）
	 */
	protected String getStringValue(Cell cell) {

		if (cell == null) {
			// セルがNULLなら、NULLとする。
			return null;
		}

		String ret = "";

		switch (cell.getCellType()) {
		case NUMERIC:
			double numericValue = cell.getNumericCellValue();
			ret = String.valueOf((long) numericValue);
			break;
		case STRING:
			ret = StringUtils.strip(cell.getStringCellValue());
			break;
		default:
			ret = cell.getStringCellValue();
			break;
		}

		return ret;
	}

	/**
	 * ログ書込処理。
	 * 
	 * @param jobExecutionId JOB実行ID
	 */
	private void writeBatchLogs(Long jobExecutionId) {

		List<MykBatchResultDetail> detailList = new ArrayList<>();

		this.batchLogs.forEach((filePath, fileNames) -> {
			fileNames.forEach((fileName, details) -> {
				for (MykBatchResultDetail detail : details) {
					detail.setJobExecutionId(jobExecutionId);
					detail.setFilePath(filePath);
					detail.setFileName(fileName);
					detailList.add(detail);
				}
			});
		});

		for (MykBatchResultDetail mykBatchResultDetail : detailList) {
			getBatchResultDetailMapper().insert(mykBatchResultDetail);
		}
	}

	/**
	 * エクセルデータ登録処理。
	 * 
	 * @param rumSyu 労務集計マップ
	 */
	private void writeExcelData(Map<String, RumSyu> rumSyu) {
		
		this.getLogger().debug(String.format("[登録内容]"));
		rumSyu.forEach((key, excelData) -> {
			RumSyu model = new RumSyu();
			BeanUtils.copyProperties(excelData, model);
			this.getLogger().debug(String.format("%s", model));
			// 必要な情報を設定
			model.setJobExecutionId(this.jobExecutionId);
			model.setNote(this.file.getName());
			getRumSyuMapper().insertExcelData(model);
		});
	}

    /**
     * 登録対象労務情報削除処理。
     * 
     * @param rumSyu 労務集計マップ
     */
    private int deleteCurrentRumData(Map<String, RumSyu> rumSyu) {

        int ret = 0;

        if (rumSyu.isEmpty()) {
            return ret;
        }

        RumSyu model = rumSyu.values().iterator().next();
        Map<String, Object> param = new HashMap<>();
        param.put("kkiym", model.getKkiym());
        param.put("tancd", model.getTancd());
        if (this.execmonth == 12) {
            // 12月分の取込だった場合は、11/21-12/20までを対象とする
            param.put("isbefore", "1");
        } else if (this.execmonth == 13) {
            // 12月末分の取込だった場合は、12/21-12/31までを対象とする
            param.put("isafter", "1");
        }

        this.getLogger().debug(String.format("会計年月： %s", model));
        ret = getRumSyuMapper().delete(param);
        if (ret > 0) {
            this.getLogger().debug(String.format("登録済データを削除しています。　削除件数： %s 件", ret));
        }

        return ret;
    }

	/**
	 * エクセル情報（ページ単位）で取得する。
	 * 
	 * @param sheet  シート
	 * @param pageNo ページ番号
	 * @return 労務情報
	 * @throws LaborException 労務費集計表取込時のエラー
	 */
	protected Map<String, RumSyu> readExcelPage(Sheet sheet, int pageNo) throws LaborException {

		// 各インデックス値の取得
		Row rowCx = laborCx.getIndex().getRow();
		Col colCx = laborCx.getIndex().getCol();

		// 会計年度
		String cellValue = this.getStringValue(sheet.getRow(rowCx.getFiscalYm()).getCell(colCx.getFiscalYm()));

		// 別メソッドで存在のチェック経由で出力されているため、こちらはチェックなしで処理を行う
		Matcher matcher = Pattern.compile("(\\d+)　+年　+([0-9０-９]+)　+月").matcher(cellValue);
		matcher.find();
		int execYear = execmonth.intValue() > 12 ? execyear.intValue() : Integer.parseInt(matcher.group(1));
		int execMonth = execmonth.intValue() > 12 ? 12 : execmonth.intValue();
		String fiscalYm = String.format("%s%s", String.valueOf(execYear),
				StringUtils.leftPad(String.valueOf(execMonth), 2, "0"));

		// 社員番号
		try {
			tanCd = String.format("%06d", this.getIntValue(sheet.getRow(rowCx.getEmpNo()).getCell(colCx.getEmpNo())));
		} catch (IllegalStateException ie) {
			tanCd = String.format("%6s", this.getStringValue(sheet.getRow(rowCx.getEmpNo()).getCell(colCx.getEmpNo()))).replace(" ", "0");
		}

		if (this.kojJcuDataViewMap == null) {
			// 工事受注データVIEWの情報が存在しなければ、データを取得しておく
			this.kojJcuDataViewMap = new HashMap<>();
			List<TConstOrd> kojJcuDataViewList = tConstOrdMapper.select();
			for (TConstOrd kojJcuDataView : kojJcuDataViewList) {
				this.kojJcuDataViewMap.put(kojJcuDataView.getKojJcuDataKey(), kojJcuDataView);
			}
		}

		LocalDate initDate = LocalDate.of(1900, 1, 1);
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");

		Map<String, RumSyu> ret = new HashMap<>();
		boolean isComplete = true;
		pageLoop: for (int i = 0; i < 6; i++) {

			try {
				// 行番号は都度リセットする
				int workInfoStartRow = laborCx.getStartRowNo() + (pageNo * laborCx.getRowsPerPage());
				// 列番号は担当労務単位で横に移動する
				int readCellNo = laborCx.getStartColNo() + (i * laborCx.getRowsPerProj());
				this.getLogger().debug(String.format("業務情報　読み込みセル番号： %s, %s", workInfoStartRow, readCellNo));

				Cell cell = sheet.getRow(workInfoStartRow).getCell(readCellNo);
				if (cell == null || StringUtils.isEmpty(StringUtils.strip(cell.getStringCellValue()))) {
					// 物件情報が空の場合は、それ以上何も行わない
					this.getLogger().debug("物件情報が空のため、次のプロジェクト情報にスキップします。");
					break;
				}

				// 各種情報を取得する
				String projectNo = this.getStringValue(sheet.getRow(++workInfoStartRow).getCell(readCellNo));
				String orderNo = StringUtils.strip(this.getStringValue(sheet.getRow(++workInfoStartRow).getCell(readCellNo)));
				String jcuGyoNo = StringUtils.strip(this.getStringValue(sheet.getRow(++workInfoStartRow).getCell(readCellNo)));
				if (StringUtils.isEmpty(projectNo) && StringUtils.isEmpty(orderNo) && StringUtils.isEmpty(jcuGyoNo)) {
					// すべて空だった場合は次の行に進む
					this.getLogger().debug(String.format("PJ番号、受注番号、受注行番号がすべて空のため、次のプロジェクト情報へスキップします。 工事名:%s", cell.getStringCellValue()));
					continue;
				}

				if (StringUtils.equals("000000", projectNo)) {
					// プロジェクト番号 = "000000"の場合は、取込を無視する。
					this.getLogger().debug(String.format("PJ番号 = 000000 なので次のプロジェクト情報にスキップします。 工事名:%s", cell.getStringCellValue()));
					continue;
				}

				RumSyu rumSyu = new RumSyu();
				rumSyu.setKkiym(fiscalYm); // 会計年月
				rumSyu.setTancd(tanCd); // 担当者コード
				rumSyu.setColno(pageNo * 6 + (i + 1)); // 項番
				rumSyu.setPrjctno(StringUtils.strip(projectNo)); // PJ番号
				rumSyu.setJcuno(orderNo); // 受注番号
				// 行番号は"001"/"1"のパターンがあるので、一度数値に変更後、文字列に戻す。
				if (!StringUtils.isEmpty(jcuGyoNo)) {
					jcuGyoNo = String.valueOf(Integer.valueOf(jcuGyoNo));
				}
				rumSyu.setJcugyono(jcuGyoNo); // 行番号

				// プロジェクト情報設定処理
				this.setRumSyuPrjInfo(rumSyu, kojJcuDataViewMap);

				rumSyu.setSgyotyp2(this.getStringValue(sheet.getRow(++workInfoStartRow).getCell(readCellNo))); // 作業区分2
				// 作業区分1
				String sgyoTyp1 = this.getStringValue(sheet.getRow(workInfoStartRow).getCell(readCellNo + laborCx.getRowsPerSgyotyp1()));
				rumSyu.setSgyotyp1(StringUtils.isEmpty(sgyoTyp1) ? StringUtils.EMPTY : StringUtils.leftPad(sgyoTyp1, 2, "0")); // 作業区分1

				rumSyu.setNipbrityp("0"); // 日報分類区分（固定値）

				// 相関チェックを行う
				this.checkInputCorrelation(rumSyu);

				// 作業時間の列まで強制的に移動する
				workInfoStartRow += 2;

				Cell workTimeCell = null;
				Cell indexCell = null;

				do {
					// 月日を取得
					workTimeCell = sheet.getRow(workInfoStartRow).getCell(readCellNo);
					if (workTimeCell != null && !CellType.BLANK.equals(workTimeCell.getCellType())) {
						// 作業時間が入力されていた場合
						Double subWorkTime = this.getDoubleValue(workTimeCell);
						
						// 新規行を作成
						RumSyu entity = new RumSyu();
						BeanUtils.copyProperties(rumSyu, entity);

						int dayBySerial = Integer.MIN_VALUE;
						try {
							dayBySerial = this.getDayBySerial(sheet.getRow(workInfoStartRow).getCell(laborCx.getIndex().getDay()));
							dayBySerial -= 1;
							dayBySerial -= (dayBySerial > 60 ? 1 : 0);
						} catch (IllegalStateException e) {
							// ここでこのエラーが発生する場合は、日付読み込み時のエラーが発生している
							// そのため、上記取得時はログを取得して、次の行へ進ませる。
							this.setErrorLogs("日付読込時にエラーが発生しています。");
							isComplete = false;
							continue pageLoop;
						}

						// 作業日の設定
						entity.setSgyodate(initDate.plusDays(dayBySerial).format(dtf));
						entity.setSgyotime(subWorkTime);

						this.getLogger().debug(String.format("[読取] %s - %s", entity.getKeyCode(), entity.getSgyotime()));

						ret.put(entity.getKeyCode(), entity);
					}

					workInfoStartRow++;
					indexCell = sheet.getRow(workInfoStartRow).getCell(laborCx.getIndex().getMonth());

				} while (indexCell == null || !CellType.STRING.equals(indexCell.getCellType())
						|| !StringUtils.equals("合計", this.getStringValue(indexCell)));

			} catch (IncorrProjectException e) {
				// プロジェクト情報が間違っていた場合は、その情報は出力しておく
				this.setErrorLogs(e.getMessage());
				isComplete = false;
			}
		}
		
		if (!isComplete) {
			throw new LaborException(String.format("%s ページ読み取り時に不具合が発生しました。", (pageNo + 1)), this.getFile());
		}

		return ret;
	}

	/**
	 * エクセルのシート読込処理。
	 * 
	 * @param sheet エクセルシート
	 * @return シート全体の労務情報
	 */
	private Map<String, RumSyu> readExcelSheet(Sheet sheet) throws LaborException {

		boolean hasException = false;

		Map<String, RumSyu> ret = new HashMap<>();

		for (int i = 0; i < 5; i++) {
			// 最大5ページ分読み込ませる必要がある
			try {
				Map<String, RumSyu> readExcelPage = this.readExcelPage(sheet, i);
				ret.putAll(readExcelPage);
			} catch (LaborException le) {
				hasException = true;
			}
		}

		if (hasException) {
			throw new LaborException("ファイル読み取り中に失敗しました。", this.file);
		}

		return ret;
	}

	/**
	 * 正しいファイルかどうか判定処理。
	 * 
	 * @param sheet エクセルシート
	 * @return 正しいファイルの場合はtrue, そうでなければfalse
	 * @throws LaborException 労務費集計表取込時のエラー
	 */
	private void isCorrectSheet(Sheet sheet) throws LaborException {
		
		try {
			// 各インデックス値の取得
			Row rowCx = laborCx.getIndex().getRow();
			Col colCx = laborCx.getIndex().getCol();

			// ファイルタイトル
			String fileTitle = this.getStringValue(sheet.getRow(rowCx.getFileName()).getCell(colCx.getFileName()));
			if (!StringUtils.startsWith(fileTitle, "労務費集計表")) {
				throw new LaborException("「労務費集計表」のタイトルが見つからないため、読込を中止します。", this.file);
			}
			
			// 会計年月表記
			String fiscalTitle = this.getStringValue(sheet.getRow(rowCx.getFiscalYm()).getCell(colCx.getFiscalYm()));
			Matcher matcher = Pattern.compile("(\\d+)　+年　+([0-9０-９]+)　+月").matcher(fiscalTitle);
			int execYear = execmonth.intValue() > 12 ? execyear.intValue() + 1 : execyear;
			int execMonth = execmonth.intValue() > 12 ? 1 : execmonth.intValue();
			if (!matcher.find() || Integer.parseInt(matcher.group(1)) != execYear
					|| Integer.parseInt(matcher.group(2)) != execMonth) {
				throw new LaborException("会計年月が正しく記載されていないため、読込を中止します。", this.file);
			}
		} catch (LaborException e) {
			throw e;
		} catch (Exception e) {
			throw new LaborException("正しい「労務費集計表」ではありません。ファイルを確認してください。", this.file);
		}
	}

	/**
	 * 「全角数字」を「半角数字」へ変換処理を実施する。
	 *
	 * @param s 対象文字列
	 * @return 変換結果
	 */
	private String toHalfWidth(String s) {
		StringBuilder sb = new StringBuilder(s);
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (0xFF10 <= c && c <= 0xFF19) {
				sb.setCharAt(i, (char) (c - 0xFEE0));
			}
		}
		return sb.toString();
	}

	/**
	 * 対象シート取得処理。
	 * 
	 * @param workbook Workbook
	 * @param numberOfSheets シート番号
	 * @return 対象シート
	 */
	private Sheet getTargetSheet(Workbook workbook, int numberOfSheets) {
		
		// 実行月に相当するシート名の存在チェック
		// ただし、12月と1月は少し特殊。12月は、11/21-12/20 だが、実は12/21-30 も、12月として計上するが、フィアルは翌年分に存在している。
		// 1月は、1/1-1/21 となる。どちらもシート名が特殊なので、それを加味して判定する。
		Sheet sheet = null;
		String sheetName = String.format("%s月", String.valueOf(this.execmonth));
		if (this.execmonth == 13 || this.execmonth == 1) {
			// 12/21-12/30 または1月分はシート名は特殊なので、単純にシート名との一致だけでよい。
			sheetName = this.execmonth == 13 ? "１月①（～12月末）" : "１月②";

			for (int i = 0; i < numberOfSheets; i++) {
				Sheet workSheet = workbook.getSheetAt(i);
				if (!StringUtils.equals(sheetName, workSheet.getSheetName())) {
					continue;
				}
				sheet = workSheet;
				break;
			}
		} else {
			// 特殊なシート名でない限り、1～9月は全角、10～12月は半角で記載されています。
			// シートのタイトルにある月表記はすべて全角数値なので判定処理を分岐している。
			Pattern pattern = Pattern.compile("([０-９]|[0-2]+)月");
			for (int i = 0; i < numberOfSheets; i++) {
				Sheet workSheet = workbook.getSheetAt(i);
				if (!StringUtils.equals(sheetName, this.toHalfWidth(workSheet.getSheetName()))) {
					continue;
				}
				Matcher matcher = pattern.matcher(workSheet.getSheetName());
				if (!matcher.find()) {
					continue;
				}
				sheet = workSheet;
				break;
			}
		}
		
		return sheet;
	}

	/**
	 * エクセルファイル処理。
	 * 
	 * @param file ファイル
	 * @return 正しく読込処理できた場合は1、そうでなければ0
	 * @throws LaborException 労務費集計表取込時のエラー
	 * @throws IOException Excel読込失敗時
	 */
	private int processExcelFile(File file) throws LaborException, IOException {

		int ret = 1;

		// 対象となるファイルを設定しておく
		this.setFileInfo(file);
		
		try (FileInputStream fis = new FileInputStream(file);
				Workbook workbook = new XSSFWorkbook(fis);
				FileOutputStream outputStream = new FileOutputStream(file)) {
			workbook.write(outputStream);
		}

		try (FileInputStream fis = new FileInputStream(file); Workbook workbook = new XSSFWorkbook(fis)) {

			int numberOfSheets = workbook.getNumberOfSheets();
			if (laborCx.getSheetCount() != numberOfSheets) {
				// 設計のシート数が設定値以外であれば、読込の対象外とする。
				throw new LaborException("シート数が異なります。最新の労務費集計表か確認してください。", this.file);
			}
			
			Sheet sheet = this.getTargetSheet(workbook, numberOfSheets);
			if (sheet == null) {
				// 実行月に相当するシートが存在しなかった場合は、処理を終了する。
				throw new LaborException("読込対象となるシートが存在しません。", this.file);
			}

			// シートの所定箇所に特定の記述があるかどうかを確認する。
			this.isCorrectSheet(sheet);

			// エクセルシートの読込を行う。
			Map<String, RumSyu> readExcelSheet = this.readExcelSheet(sheet);

			// 当月データを削除する
			int deleteCount = this.deleteCurrentRumData(readExcelSheet);

			// 読み込んだ情報をDBに書き込みを行う。
			this.writeExcelData(readExcelSheet);

            // 完了メッセージを登録
            this.setCompleteLog(readExcelSheet.keySet().size(), deleteCount);
		}

		// 現在のディレクトリから、バックアップディレクトリの存在チェックを行う
		String backupDir = this.getConfigValue(MykConfigKey.BACKUP_DIR);
		Path destPath = Paths.get(Path.of(file.getAbsolutePath()).getParent() + backupDir + "/" + this.bakDirDate,
				file.getName());

		if (!Files.exists(destPath.getParent())) {
			// ディレクトリが存在してなければ、ディレクトリを作成する
			Files.createDirectories(destPath.getParent());
		}

		// ファイルは上書きで移動する。
		Files.move(file.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);

		this.getLogger().debug(String.format("ファイルを退避しました。"));

		return ret;
	}

	/**
	 * 対象ファイル判定処理。
	 * 
	 * @param file ファイル
	 * @return 対象ファイルの場合true、そうでなければfalse
	 */
	private boolean isTargetFile(File file) {

		if (!file.isFile()) {
			// ファイルじゃなかったら、何もしない。
			return false;
		}
		String fileName = file.getName();
		if (!fileName.endsWith(".xlsm")) {
			// エクセルファイルじゃなかったら、何もしない。
			return false;
		}
		if (StringUtils.startsWith(fileName, "~")) {
			// 一時ファイルだったら、何もしない
			return false;
		}
		
		return true;
	}

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		this.getLogger().debug(String.format("** 実施年： %s", execyear));
		this.getLogger().debug(String.format("** 実施月： %s", execmonth));
		this.getLogger().debug(String.format("** 実行パス： %s", execpath));
		
		try {
			// パスを取得
			String targetPath = this.getConfigValue(MykConfigKey.FILE_ROOT_PATH) + (StringUtils.isEmpty(execpath) ? StringUtils.EMPTY : execpath);
			Path path = Paths.get(targetPath);
			if (!Files.exists(path)) {
				// 指定ディレクトリがなければ、何も行わない。
				contribution.setExitStatus(new ExitStatus(ExitStatus.STOPPED.getExitCode(), 
						String.format("指定したディレクトリが存在しないため、処理を終了します。　対象：%s", path)));
				return RepeatStatus.FINISHED;
			}
			
			// JOBID取得
			this.jobExecutionId = contribution.getStepExecution().getJobExecution().getId();

			String skipDir = this.getConfigValue(MykConfigKey.SKIP_DIRS);
			List<Path> targetDirs = CommonUtils.getDirList(path, skipDir);

			int fileCount = 0;
			int execCount = 0;
			this.bakDirDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
			for (Path targetDir : targetDirs) {
				File dir = targetDir.toFile();
				for (File file : dir.listFiles()) {

                    // 担当者コードの初期化
                    this.tanCd = StringUtils.EMPTY;

					if (!this.isTargetFile(file)) {
						// 対象のファイルでない場合は、次のファイルとする
						continue;
					}

					fileCount++;

					// ファイルを処理する
					try {
						execCount += this.processExcelFile(file);
					} catch (Exception e) {
						this.setErrorLogs(e.getMessage());
					}
				}
			}
			
			if (fileCount == 0) {
				// 対象ファイルが存在しなければ、処理を終了する
				contribution.setExitStatus(new ExitStatus(ExitStatus.COMPLETED.getExitCode(), "対象ファイルが存在しなかったため、処理を終了します。"));
				return RepeatStatus.FINISHED;
			}

			// ログの書き込み
			this.writeBatchLogs(jobExecutionId);

			MykBatchResultDetail mykBatchResultDetail = new MykBatchResultDetail();
			mykBatchResultDetail.setJobExecutionId(contribution.getStepExecution().getJobExecutionId());
			mykBatchResultDetail.setMessageType(MykBatchResultDetail.TYPE_ERROR);
			if (getBatchResultDetailMapper().countErrorMessage(mykBatchResultDetail) > 0) {
				// もし入力エラーが発生してる場合は、処理を中断する
				contribution.setExitStatus(
						new ExitStatus(ExitStatus.STOPPED.getExitCode(), "取込できなかったファイルが存在します。詳細を確認してください。"));
				return RepeatStatus.FINISHED;
			}

			contribution.setExitStatus(new ExitStatus(ExitStatus.COMPLETED.getExitCode(),
					String.format("ファイル件数 %1$s /処理件数 %2$s", fileCount, execCount)));

			this.getLogger().debug(String.format("ファイル件数 %1$s /処理件数 %2$s", fileCount, execCount));

		} catch (Exception e) {
			throw e;
		}
		return RepeatStatus.FINISHED;
	}

}
