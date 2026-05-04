export interface Apiary {
  id: number;
  name: string;
  beekeeperId: number;
  location: string;
  altitude: number;
  environmentType: string;
  hiveCount: number;
  establishedDate: string;
  surroundingFlora: string;
  status: string;
  images: string;
  createdAt: string;
  updatedAt: string;
}

export interface Hive {
  id: number;
  apiaryId: number;
  hiveNo: string;
  hiveType: string;
  queenYear: number;
  queenSource: string;
  populationEstimate: string;
  status: string;
  installedDate: string;
  lastInspectedAt: string;
  createdAt: string;
  updatedAt: string;
  inspectionOverdue?: boolean;
  queenTooOld?: boolean;
  healthColor?: string;
}

export interface InspectionRecord {
  id: number;
  hiveId: number;
  inspectorId: number;
  inspectionDate: string;
  weatherCondition: string;
  temperature: number;
  queenSeen: string;
  broodPattern: string;
  honeyStores: string;
  populationLevel: number;
  queenCells: string;
  pests: string;
  temperament: string;
  feedRequired: string;
  feedType: string;
  actionTaken: string;
  images: string;
  notes: string;
  nextInspectionDate: string;
  createdAt: string;
}

export interface HarvestRecord {
  id: number;
  hiveId: number;
  apiaryId: number;
  harvestDate: string;
  honeyType: string;
  weightKg: number;
  moistureContent: number;
  color: string;
  flavor: string;
  batchNo: string;
  extractionMethod: string;
  status: string;
  moistureTooHigh: boolean;
  createdAt: string;
}

export interface QualityTest {
  id: number;
  harvestBatchNo: string;
  testType: string;
  result: string;
  standard: string;
  passed: string;
  labName: string;
  testedAt: string;
  reportUrl: string;
  createdAt: string;
}

export interface Product {
  id: number;
  harvestBatchNo: string;
  name: string;
  honeyType: string;
  weightGrams: number;
  price: number;
  origin: string;
  floraSource: string;
  harvestSeason: string;
  shelfLife: string;
  storageAdvice: string;
  images: string;
  traceCode: string;
  qrCodeUrl: string;
  status: string;
  createdAt: string;
}

export interface FlowerCalendar {
  id: number;
  region: string;
  flowerName: string;
  startMonth: number;
  endMonth: number;
  nectarQuality: string;
  description: string;
  tips: string;
}

export interface BeeHealthAlert {
  id: number;
  hiveId: number;
  alertType: string;
  severity: string;
  detectedAt: string;
  resolvedAt: string;
  status: string;
  action: string;
}

export interface BeekeeperNote {
  id: number;
  beekeeperId: number;
  date: string;
  noteType: string;
  content: string;
  relatedHiveIds: string;
  createdAt: string;
}

export interface HiveHealthDashboardDTO {
  totalHives: number;
  healthyCount: number;
  attentionCount: number;
  abnormalCount: number;
  overdueInspectionCount: number;
  oldQueenCount: number;
  hiveHealthItems: HiveHealthItem[];
}

export interface HiveHealthItem {
  hiveId: number;
  hiveNo: string;
  apiaryId: number;
  apiaryName: string;
  inspectionOverdue: boolean;
  queenTooOld: boolean;
  healthColor: string;
  status: string;
  activeAlertCount: number;
}

export interface TraceInfoDTO {
  traceCode: string;
  productName: string;
  honeyType: string;
  weightGrams: number;
  floraSource: string;
  harvestSeason: string;
  shelfLife: string;
  storageAdvice: string;
  allQualityPassed: boolean;
  apiary?: ApiaryInfo;
  harvest?: HarvestInfo;
  qualityTests: QualityTestInfo[];
  beekeeper?: BeekeeperInfo;
}

export interface ApiaryInfo {
  name: string;
  altitude: number;
  environmentType: string;
  surroundingFlora: string[];
  images: string[];
  location: string;
}

export interface HarvestInfo {
  harvestDate: string;
  weightKg: number;
  moistureContent: number;
  color: string;
  flavor: string;
  extractionMethod: string;
  batchNo: string;
}

export interface QualityTestInfo {
  testType: string;
  result: string;
  standard: string;
  passed: boolean;
  labName: string;
  reportUrl: string;
}

export interface BeekeeperInfo {
  name: string;
  contact: string;
  experience: string;
}

export interface StatisticsDTO {
  totalApiaries: number;
  totalHives: number;
  healthyHiveRate: number;
  totalHarvestKg: number;
  overdueInspectionCount: number;
  activeAlertCount: number;
  harvestsByApiary: { name: string; value: number }[];
  harvestsByMonth: { month: string; value: number }[];
  harvestsByHoneyType: { name: string; value: number }[];
}

export interface PageResult<T> {
  records: T[];
  total: number;
  current: number;
  size: number;
  pages: number;
}

export interface Result<T> {
  code: number;
  message: string;
  data: T;
}
