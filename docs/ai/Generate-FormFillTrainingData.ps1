$ErrorActionPreference = 'Stop'
$system = '你是医疗器械流转多方查验平台的自动填单助手。只输出合法 JSON。字段名使用英文；字段值按用户输入或平台标准归一化；缺失字段放入 missingFields；不要编造不存在的信息。'
$out = Join-Path (Resolve-Path 'ai-training-data').Path 'form-fill-training-v1.jsonl'
if (Test-Path $out) { Remove-Item -LiteralPath $out }

function Add-Case {
  param(
    [string]$Intent,
    [string]$User,
    [hashtable]$Fields,
    [string[]]$MissingFields,
    [string]$SuggestedAction,
    [double]$Confidence
  )
  $assistant = [ordered]@{
    intent = $Intent
    fields = $Fields
    missingFields = @($MissingFields)
    suggestedAction = $SuggestedAction
    confidence = $Confidence
  }
  $assistantContent = $assistant | ConvertTo-Json -Compress -Depth 12
  $record = [ordered]@{
    messages = @(
      [ordered]@{ role = 'system'; content = $system },
      [ordered]@{ role = 'user'; content = $User },
      [ordered]@{ role = 'assistant'; content = $assistantContent }
    )
  }
  $record | ConvertTo-Json -Compress -Depth 20 | Add-Content -LiteralPath $out -Encoding UTF8
}

$deviceCases = @(
  @{u='当前页面: 设备管理。供应商账号 supplier1。帮我登记一台移动DR，设备编号 MD-2026-XR-098，型号 XR-Mobile-A1，批次 BATCH-XR-202605，序列号 SN-XR-0098，生产厂家华康精密医疗制造厂，生产日期 2026-04-18。'; f=@{deviceCode='MD-2026-XR-098';deviceName='移动DR';deviceType='影像设备';model='XR-Mobile-A1';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-XR-202605';serialNo='SN-XR-0098';productionDate='2026-04-18'}; m=@()}
  @{u='给华康供应商新增一个磁共振兼容输注泵，编号 MD-2026-INF-021，型号 MRI-INF-P2，批号 BATCH-INF-202606，序列号 SN-INF-0021，厂家写华康精密医疗制造厂。'; f=@{deviceCode='MD-2026-INF-021';deviceName='磁共振兼容输注泵';deviceType='输注设备';model='MRI-INF-P2';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-INF-202606';serialNo='SN-INF-0021'}; m=@('productionDate')}
  @{u='供应商2这边录入多参数生命体征监护仪，设备码 MD-2026-MON-033，VITAL-M8，批次 BATCH-MON-202606，SN-MON-0033，生产日期 2026年5月9日，厂家瑞源生命科技制造中心。'; f=@{deviceCode='MD-2026-MON-033';deviceName='多参数生命体征监护仪';deviceType='监护设备';model='VITAL-M8';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-MON-202606';serialNo='SN-MON-0033';productionDate='2026-05-09'}; m=@()}
  @{u='登记高清电子内窥镜系统，编号 MD-2026-ENDO-014，型号 ENDO-HD-9，瑞源生产，供应商瑞源生物，批号 BATCH-ENDO-202605，序列号 SN-ENDO-0014。'; f=@{deviceCode='MD-2026-ENDO-014';deviceName='高清电子内窥镜系统';deviceType='内镜设备';model='ENDO-HD-9';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-ENDO-202605';serialNo='SN-ENDO-0014'}; m=@('productionDate')}
  @{u='录一个便携式超声，设备编号 MD-2026-US-006，型号 US-Portable-C3，供应商华康医疗，厂家华康精密医疗制造厂，批次 BATCH-US-202606，序列号 SN-US-0006。'; f=@{deviceCode='MD-2026-US-006';deviceName='便携式超声';deviceType='影像设备';model='US-Portable-C3';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-US-202606';serialNo='SN-US-0006'}; m=@('productionDate')}
  @{u='新增一台麻醉机，MD-2026-ANE-011，型号 ANE-Pro-7，批号 BATCH-ANE-202606，序列 SN-ANE-0011，供应商华康，生产日期 2026-05-20，有效期到 2031-05-20。'; f=@{deviceCode='MD-2026-ANE-011';deviceName='麻醉机';deviceType='手术设备';model='ANE-Pro-7';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-ANE-202606';serialNo='SN-ANE-0011';productionDate='2026-05-20';validUntil='2031-05-20'}; m=@('manufacturer')}
  @{u='把瑞源的呼吸机登记一下，设备码 MD-2026-VENT-019，型号 VENT-R5，生产厂家瑞源生命科技制造中心，批次 BATCH-VENT-202606，SN-VENT-0019。'; f=@{deviceCode='MD-2026-VENT-019';deviceName='呼吸机';deviceType='生命支持设备';model='VENT-R5';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-VENT-202606';serialNo='SN-VENT-0019'}; m=@('productionDate')}
  @{u='设备登记：血液透析机，MD-2026-HD-008，HD-Pure-2，华康医疗供应，华康精密医疗制造厂生产，批次 BATCH-HD-202605，序列号 SN-HD-0008。'; f=@{deviceCode='MD-2026-HD-008';deviceName='血液透析机';deviceType='治疗设备';model='HD-Pure-2';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-HD-202605';serialNo='SN-HD-0008'}; m=@('productionDate')}
  @{u='帮我录入除颤监护仪，设备编号 MD-2026-DEF-016，型号 DEF-Life-6，供应商瑞源，厂家瑞源生命科技制造中心，生产日期是 2026-05-13，批号 BATCH-DEF-202605。'; f=@{deviceCode='MD-2026-DEF-016';deviceName='除颤监护仪';deviceType='急救设备';model='DEF-Life-6';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-DEF-202605';productionDate='2026-05-13'}; m=@('serialNo')}
  @{u='供应商页面，新增冷链医用冰箱 MD-2026-FRIDGE-002，型号 MED-FR-450，厂家华康精密医疗制造厂，批号 BATCH-FR-202604，序列号 SN-FR-0002。'; f=@{deviceCode='MD-2026-FRIDGE-002';deviceName='冷链医用冰箱';deviceType='冷链设备';model='MED-FR-450';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-FR-202604';serialNo='SN-FR-0002'}; m=@('productionDate')}
  @{u='登记手术显微镜，编号 MD-2026-MIC-010，MIC-4K-S，瑞源生物供应，瑞源生命科技制造中心生产，SN-MIC-0010，批次 BATCH-MIC-202606。'; f=@{deviceCode='MD-2026-MIC-010';deviceName='手术显微镜';deviceType='手术设备';model='MIC-4K-S';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-MIC-202606';serialNo='SN-MIC-0010'}; m=@('productionDate')}
  @{u='新设备：全自动生化分析仪，编号 MD-2026-BIO-005，型号 BIO-Lab-900，供应商华康医疗，生产商华康精密医疗制造厂，生产日期 2026-04-30，批号 BATCH-BIO-202605。'; f=@{deviceCode='MD-2026-BIO-005';deviceName='全自动生化分析仪';deviceType='检验设备';model='BIO-Lab-900';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-BIO-202605';productionDate='2026-04-30'}; m=@('serialNo')}
  @{u='录入床旁血气分析仪，MD-2026-BGA-012，BGA-Point-3，批次 BATCH-BGA-202606，序列号 SN-BGA-0012，厂家瑞源生命科技制造中心，供应商瑞源。'; f=@{deviceCode='MD-2026-BGA-012';deviceName='床旁血气分析仪';deviceType='检验设备';model='BGA-Point-3';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-BGA-202606';serialNo='SN-BGA-0012'}; m=@('productionDate')}
  @{u='给平台加一台移动护理推车，编号 MD-2026-CART-007，型号 CART-Nurse-2，供应商华康，厂家华康精密医疗制造厂。'; f=@{deviceCode='MD-2026-CART-007';deviceName='移动护理推车';deviceType='护理设备';model='CART-Nurse-2';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd'}; m=@('batchNo','serialNo','productionDate')}
  @{u='供应商2登记数字心电图机，MD-2026-ECG-025，ECG-12Pro，SN-ECG-0025，批次 BATCH-ECG-202606，生产日期 2026-05-18。'; f=@{deviceCode='MD-2026-ECG-025';deviceName='数字心电图机';deviceType='诊断设备';model='ECG-12Pro';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-ECG-202606';serialNo='SN-ECG-0025';productionDate='2026-05-18'}; m=@('manufacturer')}
  @{u='登记输液工作站，设备编号 MD-2026-INFST-003，型号 INF-Station-5，华康医疗，批号 BATCH-INFST-202605，SN-INFST-0003，厂家华康精密医疗制造厂。'; f=@{deviceCode='MD-2026-INFST-003';deviceName='输液工作站';deviceType='输注设备';model='INF-Station-5';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-INFST-202605';serialNo='SN-INFST-0003'}; m=@('productionDate')}
  @{u='帮我把医用离心机录进去，编号 MD-2026-CEN-018，型号 CEN-Lab-8，供应商瑞源，序列 SN-CEN-0018，生产日期 2026-05-05。'; f=@{deviceCode='MD-2026-CEN-018';deviceName='医用离心机';deviceType='实验设备';model='CEN-Lab-8';supplierName='Ruiyuan Biomed Tech Co Ltd';serialNo='SN-CEN-0018';productionDate='2026-05-05'}; m=@('manufacturer','batchNo')}
  @{u='新增消毒供应中心用的低温等离子灭菌器，编号 MD-2026-STER-009，STER-Plasma-6，华康供应，批次 BATCH-STER-202604，SN-STER-0009。'; f=@{deviceCode='MD-2026-STER-009';deviceName='低温等离子灭菌器';deviceType='消毒设备';model='STER-Plasma-6';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-STER-202604';serialNo='SN-STER-0009'}; m=@('manufacturer','productionDate')}
  @{u='登记康复训练机器人，MD-2026-REHAB-001，型号 REHAB-Robot-L2，瑞源生物，厂家瑞源生命科技制造中心，批次 BATCH-REHAB-202606。'; f=@{deviceCode='MD-2026-REHAB-001';deviceName='康复训练机器人';deviceType='康复设备';model='REHAB-Robot-L2';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-REHAB-202606'}; m=@('serialNo','productionDate')}
  @{u='供应商1新增一台移动C臂，编号 MD-2026-CARM-004，CARM-Mobile-4，厂家华康精密医疗制造厂，SN-CARM-0004。'; f=@{deviceCode='MD-2026-CARM-004';deviceName='移动C臂';deviceType='影像设备';model='CARM-Mobile-4';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';serialNo='SN-CARM-0004'}; m=@('batchNo','productionDate')}
  @{u='录入瑞源供应的眼科OCT，设备号 MD-2026-OCT-013，OCT-Retina-8，批次 BATCH-OCT-202605，序列号 SN-OCT-0013，有效期 2031-05-01。'; f=@{deviceCode='MD-2026-OCT-013';deviceName='眼科OCT';deviceType='眼科设备';model='OCT-Retina-8';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-OCT-202605';serialNo='SN-OCT-0013';validUntil='2031-05-01'}; m=@('manufacturer','productionDate')}
  @{u='把口腔全景机登记到系统，编号 MD-2026-DENT-017，型号 DENT-Pano-2，华康医疗供应，厂家华康精密医疗制造厂，批号 BATCH-DENT-202606。'; f=@{deviceCode='MD-2026-DENT-017';deviceName='口腔全景机';deviceType='口腔设备';model='DENT-Pano-2';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-DENT-202606'}; m=@('serialNo','productionDate')}
  @{u='登记医用空气压缩机 MD-2026-AIR-020，AIR-Med-10，瑞源供应，SN-AIR-0020，生产日期 2026-05-22。'; f=@{deviceCode='MD-2026-AIR-020';deviceName='医用空气压缩机';deviceType='辅助设备';model='AIR-Med-10';supplierName='Ruiyuan Biomed Tech Co Ltd';serialNo='SN-AIR-0020';productionDate='2026-05-22'}; m=@('manufacturer','batchNo')}
  @{u='新增病理切片扫描仪，MD-2026-PATH-015，PATH-Scan-3，供应商华康，厂家华康精密医疗制造厂，批次 BATCH-PATH-202605，序列 SN-PATH-0015。'; f=@{deviceCode='MD-2026-PATH-015';deviceName='病理切片扫描仪';deviceType='病理设备';model='PATH-Scan-3';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-PATH-202605';serialNo='SN-PATH-0015'}; m=@('productionDate')}
  @{u='供应商2录入医用真空负压机组，编号 MD-2026-VAC-023，VAC-Med-2，批次 BATCH-VAC-202606，厂家瑞源生命科技制造中心。'; f=@{deviceCode='MD-2026-VAC-023';deviceName='医用真空负压机组';deviceType='辅助设备';model='VAC-Med-2';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-VAC-202606'}; m=@('serialNo','productionDate')}
  @{u='登记一台智能药柜，设备码 MD-2026-CAB-028，CAB-Med-6，华康医疗，批号 BATCH-CAB-202606，SN-CAB-0028，生产日期 2026-05-25。'; f=@{deviceCode='MD-2026-CAB-028';deviceName='智能药柜';deviceType='药房设备';model='CAB-Med-6';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-CAB-202606';serialNo='SN-CAB-0028';productionDate='2026-05-25'}; m=@('manufacturer')}
  @{u='新增手术动力系统，MD-2026-POWER-030，POWER-Surg-5，瑞源生命科技制造中心生产，瑞源生物供应，SN-POWER-0030。'; f=@{deviceCode='MD-2026-POWER-030';deviceName='手术动力系统';deviceType='手术设备';model='POWER-Surg-5';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';serialNo='SN-POWER-0030'}; m=@('batchNo','productionDate')}
  @{u='帮我登记一台移动查房平板推车，编号 MD-2026-ROUND-031，ROUND-Cart-1，供应商华康医疗，批次 BATCH-ROUND-202606。'; f=@{deviceCode='MD-2026-ROUND-031';deviceName='移动查房平板推车';deviceType='信息化设备';model='ROUND-Cart-1';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-ROUND-202606'}; m=@('manufacturer','serialNo','productionDate')}
  @{u='录入医用制氧机，设备编号 MD-2026-OXY-032，OXY-Med-20，厂家瑞源生命科技制造中心，供应商瑞源，批号 BATCH-OXY-202606，生产日期 2026-05-28。'; f=@{deviceCode='MD-2026-OXY-032';deviceName='医用制氧机';deviceType='生命支持设备';model='OXY-Med-20';manufacturer='瑞源生命科技制造中心';supplierName='Ruiyuan Biomed Tech Co Ltd';batchNo='BATCH-OXY-202606';productionDate='2026-05-28'}; m=@('serialNo')}
  @{u='设备登记，便携式肺功能仪，MD-2026-PFT-034，PFT-Air-3，华康供应，华康精密制造，SN-PFT-0034，批次 BATCH-PFT-202606。'; f=@{deviceCode='MD-2026-PFT-034';deviceName='便携式肺功能仪';deviceType='诊断设备';model='PFT-Air-3';manufacturer='华康精密医疗制造厂';supplierName='Huakang Medical Supply Co Ltd';batchNo='BATCH-PFT-202606';serialNo='SN-PFT-0034'}; m=@('productionDate')}
)
foreach ($c in $deviceCases) {
  $action = if (@($c.m).Count -eq 0) { 'APPLY_TO_FORM' } else { 'ASK_CLARIFICATION' }
  Add-Case 'DEVICE_REGISTER' $c.u $c.f $c.m $action 0.86
}

$purchaseCases = @(
  @{u='医院A想采购 MD-2026-MRI-001 这台磁共振兼容输注泵，供应商华康，用于放射科MR检查室扩容。'; f=@{deviceCode='MD-2026-MRI-001';supplierName='Huakang Medical Supply Co Ltd';hospitalName='First Peoples Hospital';remark='用于放射科MR检查室扩容'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮第一人民医院向华康医疗申请采购那台移动DR，设备编号 MD-2026-XR-001，备注急诊影像临时增补。'; f=@{deviceCode='MD-2026-XR-001';supplierName='Huakang Medical Supply Co Ltd';hospitalName='First Peoples Hospital';remark='急诊影像临时增补'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院B要买瑞源的生命体征监护仪，设备码 MD-2026-MON-001，给ICU新增床位使用。'; f=@{deviceCode='MD-2026-MON-001';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Second Central Hospital';remark='给ICU新增床位使用'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第二中心医院向瑞源生物采购高清电子内窥镜系统 MD-2026-ENDO-001，消化内镜中心用。'; f=@{deviceCode='MD-2026-ENDO-001';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Second Central Hospital';remark='消化内镜中心用'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院C申请采购华康那台便携式超声，编号 MD-2026-US-006，康复病区床旁检查。'; f=@{deviceCode='MD-2026-US-006';supplierName='Huakang Medical Supply Co Ltd';hospitalName='Third Rehabilitation Hospital';remark='康复病区床旁检查'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮医院A下个采购申请，设备是 MD-2026-ANE-011，麻醉科要用，供应商华康。'; f=@{deviceCode='MD-2026-ANE-011';supplierName='Huakang Medical Supply Co Ltd';hospitalName='First Peoples Hospital';remark='麻醉科要用'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第一人民医院想采购瑞源的呼吸机 MD-2026-VENT-019，原因是呼吸治疗中心新增病区。'; f=@{deviceCode='MD-2026-VENT-019';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='First Peoples Hospital';remark='呼吸治疗中心新增病区'}; m=@(); a='APPLY_TO_FORM'}
  @{u='给医院B采购 MD-2026-DEF-016，急诊抢救室备用，供应商瑞源。'; f=@{deviceCode='MD-2026-DEF-016';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Second Central Hospital';remark='急诊抢救室备用'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第三康复医院要买一台康复训练机器人，瑞源供应，设备号 MD-2026-REHAB-001。'; f=@{deviceCode='MD-2026-REHAB-001';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Third Rehabilitation Hospital';remark=''}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院A申请采购华康移动C臂 MD-2026-CARM-004，手术室临时增强影像能力。'; f=@{deviceCode='MD-2026-CARM-004';supplierName='Huakang Medical Supply Co Ltd';hospitalName='First Peoples Hospital';remark='手术室临时增强影像能力'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮第二中心医院向华康采购病理切片扫描仪 MD-2026-PATH-015，病理科数字化归档。'; f=@{deviceCode='MD-2026-PATH-015';supplierName='Huakang Medical Supply Co Ltd';hospitalName='Second Central Hospital';remark='病理科数字化归档'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院C需要采购一台医用制氧机，设备 MD-2026-OXY-032，供应商瑞源，给康复病区备用。'; f=@{deviceCode='MD-2026-OXY-032';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Third Rehabilitation Hospital';remark='给康复病区备用'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第一人民医院想向华康买移动护理推车 MD-2026-CART-007，用于新病区护士站。'; f=@{deviceCode='MD-2026-CART-007';supplierName='Huakang Medical Supply Co Ltd';hospitalName='First Peoples Hospital';remark='用于新病区护士站'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮医院B采购眼科OCT MD-2026-OCT-013，瑞源生物供应，眼科门诊升级。'; f=@{deviceCode='MD-2026-OCT-013';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Second Central Hospital';remark='眼科门诊升级'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院C要向华康采购口腔全景机 MD-2026-DENT-017。'; f=@{deviceCode='MD-2026-DENT-017';supplierName='Huakang Medical Supply Co Ltd';hospitalName='Third Rehabilitation Hospital';remark=''}; m=@(); a='APPLY_TO_FORM'}
  @{u='给第一医院申请采购血液透析机 MD-2026-HD-008，供应商华康，血透中心扩容。'; f=@{deviceCode='MD-2026-HD-008';supplierName='Huakang Medical Supply Co Ltd';hospitalName='First Peoples Hospital';remark='血透中心扩容'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第二医院想买一台手术显微镜，瑞源供应，设备编号 MD-2026-MIC-010。'; f=@{deviceCode='MD-2026-MIC-010';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Second Central Hospital';remark=''}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮医院A从华康采购输液工作站 MD-2026-INFST-003，用于日间输液中心。'; f=@{deviceCode='MD-2026-INFST-003';supplierName='Huakang Medical Supply Co Ltd';hospitalName='First Peoples Hospital';remark='用于日间输液中心'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院C申请采购便携肺功能仪 MD-2026-PFT-034，华康供应，用于康复评估。'; f=@{deviceCode='MD-2026-PFT-034';supplierName='Huakang Medical Supply Co Ltd';hospitalName='Third Rehabilitation Hospital';remark='用于康复评估'}; m=@(); a='APPLY_TO_FORM'}
  @{u='给二院申请采购一台数字心电图机，设备编码 MD-2026-ECG-025，供应商瑞源，门诊心电室使用。'; f=@{deviceCode='MD-2026-ECG-025';supplierName='Ruiyuan Biomed Tech Co Ltd';hospitalName='Second Central Hospital';remark='门诊心电室使用'}; m=@(); a='APPLY_TO_FORM'}
)
foreach ($c in $purchaseCases) { Add-Case 'PURCHASE_APPLY' $c.u $c.f $c.m $c.a 0.9 }

$borrowCases = @(
  @{u='医院B想向医院A借 MD-2026-XR-001 移动DR，发热门诊临时扩容，预计 2026-05-20 归还。'; f=@{deviceCode='MD-2026-XR-001';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Second Central Hospital';reason='发热门诊临时扩容';expectedReturnDate='2026-05-20'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮第三康复医院向第一人民医院借便携超声 MD-2026-US-006，用于床旁康复评估，下周五还。'; f=@{deviceCode='MD-2026-US-006';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Third Rehabilitation Hospital';reason='用于床旁康复评估';expectedReturnDate='下周五'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第二中心医院向第一医院借移动C臂 MD-2026-CARM-004，骨科手术支援，6月2日前归还。'; f=@{deviceCode='MD-2026-CARM-004';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Second Central Hospital';reason='骨科手术支援';expectedReturnDate='2026-06-02'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院A想向医院B借生命体征监护仪 MD-2026-MON-001，ICU 临时加床，预计 2026-05-25 归还。'; f=@{deviceCode='MD-2026-MON-001';lenderHospitalName='Second Central Hospital';borrowerHospitalName='First Peoples Hospital';reason='ICU 临时加床';expectedReturnDate='2026-05-25'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第三康复医院需要向二院借除颤监护仪 MD-2026-DEF-016，院内急救演练，5月18日还。'; f=@{deviceCode='MD-2026-DEF-016';lenderHospitalName='Second Central Hospital';borrowerHospitalName='Third Rehabilitation Hospital';reason='院内急救演练';expectedReturnDate='2026-05-18'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院B申请向医院C借康复训练机器人 MD-2026-REHAB-001，短期联合康复项目，月底归还。'; f=@{deviceCode='MD-2026-REHAB-001';lenderHospitalName='Third Rehabilitation Hospital';borrowerHospitalName='Second Central Hospital';reason='短期联合康复项目';expectedReturnDate='月底'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮第一医院向第二中心医院借眼科OCT MD-2026-OCT-013，义诊筛查用，2026-05-30 前还。'; f=@{deviceCode='MD-2026-OCT-013';lenderHospitalName='Second Central Hospital';borrowerHospitalName='First Peoples Hospital';reason='义诊筛查用';expectedReturnDate='2026-05-30'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院C向医院A借输液工作站 MD-2026-INFST-003，日间病房临时周转，归还日期 2026-05-28。'; f=@{deviceCode='MD-2026-INFST-003';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Third Rehabilitation Hospital';reason='日间病房临时周转';expectedReturnDate='2026-05-28'}; m=@(); a='APPLY_TO_FORM'}
  @{u='二院想向一院借血液透析机 MD-2026-HD-008，透析中心备用，预计 2026-06-05 归还。'; f=@{deviceCode='MD-2026-HD-008';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Second Central Hospital';reason='透析中心备用';expectedReturnDate='2026-06-05'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第一人民医院向第三康复医院借医用制氧机 MD-2026-OXY-032，呼吸病区临时备用，一周后还。'; f=@{deviceCode='MD-2026-OXY-032';lenderHospitalName='Third Rehabilitation Hospital';borrowerHospitalName='First Peoples Hospital';reason='呼吸病区临时备用';expectedReturnDate='一周后'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮医院B借医院A的病理切片扫描仪 MD-2026-PATH-015，病理会诊项目用，2026-06-01 归还。'; f=@{deviceCode='MD-2026-PATH-015';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Second Central Hospital';reason='病理会诊项目用';expectedReturnDate='2026-06-01'}; m=@(); a='APPLY_TO_FORM'}
  @{u='三院向二院借数字心电图机 MD-2026-ECG-025，康复门诊筛查，5月26号还。'; f=@{deviceCode='MD-2026-ECG-025';lenderHospitalName='Second Central Hospital';borrowerHospitalName='Third Rehabilitation Hospital';reason='康复门诊筛查';expectedReturnDate='2026-05-26'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院A想向二院借高清电子内窥镜系统 MD-2026-ENDO-001，消化中心会诊，2026-05-23 归还。'; f=@{deviceCode='MD-2026-ENDO-001';lenderHospitalName='Second Central Hospital';borrowerHospitalName='First Peoples Hospital';reason='消化中心会诊';expectedReturnDate='2026-05-23'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第二中心医院要借第三康复医院的医用空气压缩机 MD-2026-AIR-020，呼吸治疗项目，预计 2026-05-29 还。'; f=@{deviceCode='MD-2026-AIR-020';lenderHospitalName='Third Rehabilitation Hospital';borrowerHospitalName='Second Central Hospital';reason='呼吸治疗项目';expectedReturnDate='2026-05-29'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第一医院向三院借便携肺功能仪 MD-2026-PFT-034，肺康复评估联合门诊，6月3日归还。'; f=@{deviceCode='MD-2026-PFT-034';lenderHospitalName='Third Rehabilitation Hospital';borrowerHospitalName='First Peoples Hospital';reason='肺康复评估联合门诊';expectedReturnDate='2026-06-03'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮医院C向医院A借冷链医用冰箱 MD-2026-FRIDGE-002，疫苗临时冷藏，2026-05-21 还。'; f=@{deviceCode='MD-2026-FRIDGE-002';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Third Rehabilitation Hospital';reason='疫苗临时冷藏';expectedReturnDate='2026-05-21'}; m=@(); a='APPLY_TO_FORM'}
  @{u='二院申请向一院借麻醉机 MD-2026-ANE-011，手术室备机，5月31日前归还。'; f=@{deviceCode='MD-2026-ANE-011';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Second Central Hospital';reason='手术室备机';expectedReturnDate='2026-05-31'}; m=@(); a='APPLY_TO_FORM'}
  @{u='医院A要向医院B借手术显微镜 MD-2026-MIC-010，眼科手术支援，2026-06-04 还。'; f=@{deviceCode='MD-2026-MIC-010';lenderHospitalName='Second Central Hospital';borrowerHospitalName='First Peoples Hospital';reason='眼科手术支援';expectedReturnDate='2026-06-04'}; m=@(); a='APPLY_TO_FORM'}
  @{u='第三康复医院想借第一医院的全自动生化分析仪 MD-2026-BIO-005，体检项目临时支撑，月底还。'; f=@{deviceCode='MD-2026-BIO-005';lenderHospitalName='First Peoples Hospital';borrowerHospitalName='Third Rehabilitation Hospital';reason='体检项目临时支撑';expectedReturnDate='月底'}; m=@(); a='APPLY_TO_FORM'}
  @{u='帮第二中心医院向三院借床旁血气分析仪 MD-2026-BGA-012，呼吸重症会诊，预计 2026-05-27 归还。'; f=@{deviceCode='MD-2026-BGA-012';lenderHospitalName='Third Rehabilitation Hospital';borrowerHospitalName='Second Central Hospital';reason='呼吸重症会诊';expectedReturnDate='2026-05-27'}; m=@(); a='APPLY_TO_FORM'}
)
foreach ($c in $borrowCases) { Add-Case 'BORROW_APPLY' $c.u $c.f $c.m $c.a 0.9 }

$regCases = @(
  @{u='监管查验 MD-2026-XR-001 的完整流转轨迹。'; f=@{queryType='DEVICE_FLOW';deviceCode='MD-2026-XR-001'}; m=@()}
  @{u='按交易哈希查一下 0xcb07014a6265241fb83d80910f65163ddd14c8a71fdf521fbd1da3b0bc7bcf20 对应哪条存证。'; f=@{queryType='TX_HASH';txHash='0xcb07014a6265241fb83d80910f65163ddd14c8a71fdf521fbd1da3b0bc7bcf20'}; m=@()}
  @{u='帮我筛选第一人民医院在 2026-05-01 到 2026-05-07 的流转记录。'; f=@{queryType='FLOW_FILTER';orgName='First Peoples Hospital';startTime='2026-05-01';endTime='2026-05-07'}; m=@()}
  @{u='监管方要看所有 BORROW_APPLY 类型事件，本月的。'; f=@{queryType='FLOW_FILTER';eventType='BORROW_APPLY';timeRange='本月'}; m=@()}
  @{u='查 MD-2026-MON-001 当前归属方和持有方。'; f=@{queryType='DEVICE_DETAIL';deviceCode='MD-2026-MON-001'}; m=@()}
  @{u='检查这条存证有没有通过哈希校验，flowId 是 10。'; f=@{queryType='VERIFY_FLOW';flowId=10}; m=@()}
  @{u='监管页面筛一下瑞源生物相关的采购审批记录。'; f=@{queryType='FLOW_FILTER';orgName='Ruiyuan Biomed Tech Co Ltd';eventType='PURCHASE_APPROVE'}; m=@()}
  @{u='根据设备编号 MD-2026-ENDO-001 查业务流转和链上存证信息。'; f=@{queryType='DEVICE_FLOW';deviceCode='MD-2026-ENDO-001';includeChainEvidence=$true}; m=@()}
  @{u='查一下第二中心医院作为借入方的所有借用记录。'; f=@{queryType='FLOW_FILTER';orgName='Second Central Hospital';businessType='BORROW';relation='borrower'}; m=@()}
  @{u='我要看今天所有 PURCHASE_RECEIVE 事件。'; f=@{queryType='FLOW_FILTER';eventType='PURCHASE_RECEIVE';timeRange='今天'}; m=@()}
  @{u='根据 txHash 0x797e14495fd2aa0325ce75e2d3903eaa17f6a93666b6a7fe951daeb9cfc4a7df 查询收货入库存证。'; f=@{queryType='TX_HASH';txHash='0x797e14495fd2aa0325ce75e2d3903eaa17f6a93666b6a7fe951daeb9cfc4a7df'}; m=@()}
  @{u='监管方想查华康医疗从 5月1日到5月31日的设备登记事件。'; f=@{queryType='FLOW_FILTER';orgName='Huakang Medical Supply Co Ltd';eventType='DEVICE_REGISTER';startTime='2026-05-01';endTime='2026-05-31'}; m=@()}
  @{u='帮我看 MD-2026-XR-001 有没有归还完成。'; f=@{queryType='DEVICE_FLOW';deviceCode='MD-2026-XR-001';focusEvent='RETURN_CONFIRM'}; m=@()}
  @{u='查所有链上状态是 MOCK_SUCCESS 的记录。'; f=@{queryType='FLOW_FILTER';chainStatus='MOCK_SUCCESS'}; m=@()}
  @{u='按照设备编号 MD-2026-OXY-032 做一次监管查验，重点看当前持有方。'; f=@{queryType='DEVICE_DETAIL';deviceCode='MD-2026-OXY-032';focusField='currentHolderOrgName'}; m=@()}
)
foreach ($c in $regCases) { Add-Case 'REGULATE_QUERY' $c.u $c.f $c.m 'APPLY_TO_FORM' 0.91 }

$missingCases = @(
  @{i='DEVICE_REGISTER';u='帮我登记一台移动DR，华康的。';f=@{deviceName='移动DR';supplierName='Huakang Medical Supply Co Ltd'};m=@('deviceCode','model','manufacturer','batchNo','serialNo','productionDate')}
  @{i='PURCHASE_APPLY';u='医院A想买一台监护仪。';f=@{hospitalName='First Peoples Hospital';deviceKeyword='监护仪'};m=@('deviceCode','supplierName')}
  @{i='BORROW_APPLY';u='帮二院借一台DR，急诊要用。';f=@{borrowerHospitalName='Second Central Hospital';deviceKeyword='DR';reason='急诊要用'};m=@('lenderHospitalName','expectedReturnDate')}
  @{i='REGULATE_QUERY';u='查一下那条交易哈希。';f=@{queryType='TX_HASH'};m=@('txHash')}
  @{i='DEVICE_REGISTER';u='录一下瑞源那台内窥镜，型号 ENDO-HD-9。';f=@{deviceName='内窥镜';model='ENDO-HD-9';supplierName='Ruiyuan Biomed Tech Co Ltd'};m=@('deviceCode','manufacturer','batchNo','serialNo','productionDate')}
  @{i='PURCHASE_APPLY';u='帮医院C向瑞源采购设备，康复科要用。';f=@{hospitalName='Third Rehabilitation Hospital';supplierName='Ruiyuan Biomed Tech Co Ltd';remark='康复科要用'};m=@('deviceCode')}
  @{i='BORROW_APPLY';u='医院A要从医院B借一下设备，下周还。';f=@{borrowerHospitalName='First Peoples Hospital';lenderHospitalName='Second Central Hospital';expectedReturnDate='下周'};m=@('deviceCode','reason')}
  @{i='REGULATE_QUERY';u='监管方想看某个设备完整轨迹。';f=@{queryType='DEVICE_FLOW'};m=@('deviceCode')}
  @{i='UNKNOWN';u='帮我处理一下这个设备。';f=@{};m=@('intent','deviceCode','targetAction')}
  @{i='BORROW_APPLY';u='三院借医院A的移动DR。';f=@{borrowerHospitalName='Third Rehabilitation Hospital';lenderHospitalName='First Peoples Hospital';deviceKeyword='移动DR'};m=@('deviceCode','reason','expectedReturnDate')}
  @{i='PURCHASE_APPLY';u='采购 MD-2026-US-006。';f=@{deviceCode='MD-2026-US-006'};m=@('hospitalName','supplierName','remark')}
  @{i='DEVICE_REGISTER';u='新增设备编号 MD-2026-NEW-001。';f=@{deviceCode='MD-2026-NEW-001'};m=@('deviceName','deviceType','model','manufacturer','supplierName','batchNo','serialNo','productionDate')}
  @{i='REGULATE_QUERY';u='看一下医院B最近的记录。';f=@{queryType='FLOW_FILTER';orgName='Second Central Hospital';timeRange='最近'};m=@('eventType')}
  @{i='PURCHASE_APPLY';u='第一医院要从华康买那台新的移动设备。';f=@{hospitalName='First Peoples Hospital';supplierName='Huakang Medical Supply Co Ltd';deviceKeyword='新的移动设备'};m=@('deviceCode')}
  @{i='BORROW_APPLY';u='借用申请，设备 MD-2026-XR-001，医院B借。';f=@{deviceCode='MD-2026-XR-001';borrowerHospitalName='Second Central Hospital'};m=@('lenderHospitalName','reason','expectedReturnDate')}
)
foreach ($c in $missingCases) { Add-Case $c.i $c.u $c.f $c.m 'ASK_CLARIFICATION' 0.74 }

$count = (Get-Content -LiteralPath $out).Count
Write-Output "Wrote $count records to $out"
