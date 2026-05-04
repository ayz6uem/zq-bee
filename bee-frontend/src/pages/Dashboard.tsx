import React, { useEffect, useState } from 'react';
import {
  Row,
  Col,
  Card,
  Statistic,
  Table,
  Tag,
  Spin,
  message,
} from 'antd';
import {
  HomeOutlined,
  DatabaseOutlined,
  BellOutlined,
  BarChartOutlined,
  WarningOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { hiveApi, healthAlertApi } from '@/api';
import type { HiveHealthDashboardDTO, BeeHealthAlert } from '@/types';
import dayjs from 'dayjs';

const Dashboard: React.FC = () => {
  const [loading, setLoading] = useState(false);
  const [healthData, setHealthData] = useState<HiveHealthDashboardDTO | null>(null);
  const [alerts, setAlerts] = useState<BeeHealthAlert[]>([]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [healthRes, alertsRes] = await Promise.all([
        hiveApi.getHealthDashboard(),
        healthAlertApi.list(1, 5),
      ]);
      setHealthData(healthRes.data.data);
      setAlerts(alertsRes.data.data.records);
    } catch (error) {
      message.error('获取数据失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const alertColumns: ColumnsType<BeeHealthAlert> = [
    {
      title: '预警类型',
      dataIndex: 'alertType',
      key: 'alertType',
      render: (text: string) => {
        const typeMap: Record<string, string> = {
          VARROA_MITE: '瓦螨',
          WAX_MOTH: '巢虫',
          CHALKBROOD: '白垩病',
          AMERICAN_FOULBROOD: '美洲幼虫腐臭病',
          QUEENLESS: '失王',
          STARVING: '饥饿',
          INSPECTION_OVERDUE: '巡检逾期',
          QUEEN_AGING: '蜂王老化',
        };
        return typeMap[text] || text;
      },
    },
    {
      title: '严重程度',
      dataIndex: 'severity',
      key: 'severity',
      render: (text: string) => {
        const colorMap: Record<string, string> = {
          LOW: 'green',
          MEDIUM: 'gold',
          HIGH: 'orange',
          CRITICAL: 'red',
        };
        const labelMap: Record<string, string> = {
          LOW: '低',
          MEDIUM: '中',
          HIGH: '高',
          CRITICAL: '紧急',
        };
        return <Tag color={colorMap[text] || 'default'}>{labelMap[text] || text}</Tag>;
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (text: string) => (
        <Tag color={text === 'ACTIVE' ? 'processing' : 'success'}>
          {text === 'ACTIVE' ? '活跃' : '已解决'}
        </Tag>
      ),
    },
    {
      title: '发现时间',
      dataIndex: 'detectedAt',
      key: 'detectedAt',
      render: (text: string) => dayjs(text).format('YYYY-MM-DD HH:mm'),
    },
  ];

  const getHealthRate = () => {
    if (!healthData) return 0;
    const { totalHives, healthyCount } = healthData;
    return totalHives > 0 ? Math.round((healthyCount / totalHives) * 100) : 0;
  };

  return (
    <Spin spinning={loading}>
      <div>
        <h2 style={{ marginBottom: 24, fontSize: 24 }}>欢迎使用蜜蜂养殖巡检与溯源系统</h2>

        <Row gutter={[16, 16]}>
          <Col xs={24} sm={12} lg={6}>
            <Card className="stats-card card-hover">
              <Statistic
                title="蜂场数量"
                value={healthData?.totalHives || 0}
                prefix={<HomeOutlined style={{ color: '#1890ff' }} />}
                suffix="个"
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card className="stats-card card-hover">
              <Statistic
                title="蜂群健康率"
                value={getHealthRate()}
                prefix={<DatabaseOutlined style={{ color: '#52c41a' }} />}
                suffix="%"
                valueStyle={{ color: getHealthRate() >= 80 ? '#52c41a' : '#faad14' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card className="stats-card card-hover">
              <Statistic
                title="待巡检蜂箱"
                value={healthData?.overdueInspectionCount || 0}
                prefix={<WarningOutlined style={{ color: '#faad14' }} />}
                suffix="箱"
                valueStyle={{ color: healthData?.overdueInspectionCount ? '#faad14' : undefined }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card className="stats-card card-hover">
              <Statistic
                title="活跃预警"
                value={alerts.filter(a => a.status === 'ACTIVE').length}
                prefix={<BellOutlined style={{ color: '#ff4d4f' }} />}
                suffix="条"
                valueStyle={{
                  color: alerts.filter(a => a.status === 'ACTIVE').length ? '#ff4d4f' : undefined,
                }}
              />
            </Card>
          </Col>
        </Row>

        <Row gutter={[16, 16]} style={{ marginTop: 24 }}>
          <Col xs={24} lg={12}>
            <Card title="健康状态分布" className="card-hover">
              {healthData && (
                <div>
                  <Row gutter={[8, 8]}>
                    <Col span={8}>
                      <div
                        style={{
                          textAlign: 'center',
                          padding: 16,
                          background: '#f6ffed',
                          borderRadius: 8,
                        }}
                      >
                        <div style={{ fontSize: 28, fontWeight: 'bold', color: '#52c41a' }}>
                          {healthData.healthyCount}
                        </div>
                        <div style={{ color: '#666' }}>正常</div>
                      </div>
                    </Col>
                    <Col span={8}>
                      <div
                        style={{
                          textAlign: 'center',
                          padding: 16,
                          background: '#fffbe6',
                          borderRadius: 8,
                        }}
                      >
                        <div style={{ fontSize: 28, fontWeight: 'bold', color: '#faad14' }}>
                          {healthData.attentionCount}
                        </div>
                        <div style={{ color: '#666' }}>关注</div>
                      </div>
                    </Col>
                    <Col span={8}>
                      <div
                        style={{
                          textAlign: 'center',
                          padding: 16,
                          background: '#fff2f0',
                          borderRadius: 8,
                        }}
                      >
                        <div style={{ fontSize: 28, fontWeight: 'bold', color: '#ff4d4f' }}>
                          {healthData.abnormalCount}
                        </div>
                        <div style={{ color: '#666' }}>异常</div>
                      </div>
                    </Col>
                  </Row>
                  <Row gutter={[8, 8]} style={{ marginTop: 16 }}>
                    <Col span={12}>
                      <div style={{ padding: 12, border: '1px solid #f0f0f0', borderRadius: 8 }}>
                        <div style={{ color: '#666', marginBottom: 4 }}>蜂王老化蜂箱</div>
                        <div style={{ fontSize: 20, fontWeight: 'bold', color: '#722ed1' }}>
                          {healthData.oldQueenCount} 箱
                        </div>
                      </div>
                    </Col>
                    <Col span={12}>
                      <div style={{ padding: 12, border: '1px solid #f0f0f0', borderRadius: 8 }}>
                        <div style={{ color: '#666', marginBottom: 4 }}>逾期巡检蜂箱</div>
                        <div style={{ fontSize: 20, fontWeight: 'bold', color: '#fa8c16' }}>
                          {healthData.overdueInspectionCount} 箱
                        </div>
                      </div>
                    </Col>
                  </Row>
                </div>
              )}
            </Card>
          </Col>

          <Col xs={24} lg={12}>
            <Card title="活跃健康预警" className="card-hover">
              <Table
                columns={alertColumns}
                dataSource={alerts}
                rowKey="id"
                pagination={false}
                size="small"
              />
              {alerts.length === 0 && (
                <div style={{ textAlign: 'center', padding: 24, color: '#999' }}>
                  暂无活跃预警
                </div>
              )}
            </Card>
          </Col>
        </Row>
      </div>
    </Spin>
  );
};

export default Dashboard;
