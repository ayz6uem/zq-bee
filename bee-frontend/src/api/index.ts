import request from '@/utils/request';
import type {
  Apiary,
  Hive,
  InspectionRecord,
  HarvestRecord,
  QualityTest,
  Product,
  FlowerCalendar,
  BeeHealthAlert,
  TraceInfoDTO,
  HiveHealthDashboardDTO,
  StatisticsDTO,
  Result,
  PageResult,
} from '@/types';

export const apiaryApi = {
  create: (data: Partial<Apiary>) => request.post<Result<Apiary>>('/apiaries', data),
  list: (page: number = 1, size: number = 10, beekeeperId?: number) =>
    request.get<Result<PageResult<Apiary>>>('/apiaries', {
      params: { page, size, beekeeperId },
    }),
  getById: (id: number) => request.get<Result<Apiary>>(`/apiaries/${id}`),
  update: (id: number, data: Partial<Apiary>) =>
    request.put<Result<Apiary>>(`/apiaries/${id}`, data),
  delete: (id: number) => request.delete<Result<void>>(`/apiaries/${id}`),
  getWithLocation: () => request.get<Result<Apiary[]>>('/apiaries/with-location'),
  getHives: (id: number) =>
    request.get<Result<Hive[]>>(`/apiaries/${id}/hives`),
};

export const hiveApi = {
  create: (apiaryId: number, data: Partial<Hive>) =>
    request.post<Result<Hive>>(`/apiaries/${apiaryId}/hives`, data),
  getById: (id: number) => request.get<Result<Hive>>(`/hives/${id}`),
  update: (id: number, data: Partial<Hive>) =>
    request.put<Result<Hive>>(`/hives/${id}`, data),
  delete: (id: number) => request.delete<Result<void>>(`/hives/${id}`),
  getHealthDashboard: () =>
    request.get<Result<HiveHealthDashboardDTO>>('/hives/health-dashboard'),
  getInspections: (id: number, page: number = 1, size: number = 10) =>
    request.get<Result<PageResult<InspectionRecord>>>(`/hives/${id}/inspections`, {
      params: { page, size },
    }),
};

export const inspectionApi = {
  submit: (hiveId: number, data: Partial<InspectionRecord>) =>
    request.post<Result<InspectionRecord>>(`/hives/${hiveId}/inspections`, data),
  submitQuick: (hiveId: number, data: Partial<InspectionRecord>) =>
    request.post<Result<InspectionRecord>>(`/hives/${hiveId}/inspections/quick`, data),
  getById: (id: number) => request.get<Result<InspectionRecord>>(`/inspections/${id}`),
};

export const harvestApi = {
  create: (data: Partial<HarvestRecord>) =>
    request.post<Result<HarvestRecord>>('/harvests', data),
  list: (page: number = 1, size: number = 10) =>
    request.get<Result<PageResult<HarvestRecord>>>('/harvests', {
      params: { page, size },
    }),
  getById: (id: number) => request.get<Result<HarvestRecord>>(`/harvests/${id}`),
  createQualityTest: (batchNo: string, data: Partial<QualityTest>) =>
    request.post<Result<QualityTest>>(`/harvests/${batchNo}/quality-tests`, data),
  getQualityTests: (batchNo: string) =>
    request.get<Result<QualityTest[]>>(`/harvests/${batchNo}/quality-tests`),
};

export const productApi = {
  create: (data: Partial<Product>) =>
    request.post<Result<Product>>('/products', data),
  list: (page: number = 1, size: number = 10) =>
    request.get<Result<PageResult<Product>>>('/products', {
      params: { page, size },
    }),
  getById: (id: number) => request.get<Result<Product>>(`/products/${id}`),
  getByBatchNo: (batchNo: string) =>
    request.get<Result<Product[]>>(`/products/batch/${batchNo}`),
};

export const traceApi = {
  getInfo: (traceCode: string) =>
    request.get<Result<TraceInfoDTO>>(`/trace/${traceCode}`),
};

export const healthAlertApi = {
  list: (page: number = 1, size: number = 10) =>
    request.get<Result<PageResult<BeeHealthAlert>>>('/health-alerts', {
      params: { page, size },
    }),
  getByHive: (hiveId: number) =>
    request.get<Result<BeeHealthAlert[]>>(`/health-alerts/hive/${hiveId}`),
  resolve: (id: number) =>
    request.put<Result<BeeHealthAlert>>(`/health-alerts/${id}/resolve`),
  getById: (id: number) => request.get<Result<BeeHealthAlert>>(`/health-alerts/${id}`),
};

export const flowerCalendarApi = {
  list: () => request.get<Result<FlowerCalendar[]>>('/flower-calendar'),
  getByMonth: (month: number) =>
    request.get<Result<FlowerCalendar[]>>(`/flower-calendar/month/${month}`),
  getByRegion: (region: string) =>
    request.get<Result<FlowerCalendar[]>>(`/flower-calendar/region/${region}`),
};

export const statsApi = {
  getStatistics: () => request.get<Result<StatisticsDTO>>('/stats'),
  export: () =>
    request.get('/stats/export', {
      responseType: 'blob',
    }),
};
