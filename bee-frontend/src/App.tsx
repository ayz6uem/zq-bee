import React, { useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Layout, Menu, theme } from 'antd';
import {
  HomeOutlined,
  DatabaseOutlined,
  FileTextOutlined,
  BarChartOutlined,
  BellOutlined,
  CalendarOutlined,
  QrcodeOutlined,
} from '@ant-design/icons';
import type { MenuProps } from 'antd';
import Dashboard from './pages/Dashboard';
import ApiaryList from './pages/apiary/ApiaryList';
import ApiaryMap from './pages/apiary/ApiaryMap';
import HiveList from './pages/hive/HiveList';
import HiveHealth from './pages/hive/HiveHealth';
import InspectionForm from './pages/inspection/InspectionForm';
import InspectionHistory from './pages/inspection/InspectionHistory';
import HarvestList from './pages/harvest/HarvestList';
import QualityTestForm from './pages/harvest/QualityTestForm';
import ProductList from './pages/product/ProductList';
import TracePage from './pages/trace/TracePage';
import HealthAlertList from './pages/alert/HealthAlertList';
import FlowerCalendar from './pages/calendar/FlowerCalendar';
import StatisticsPage from './pages/stats/StatisticsPage';

const { Header, Sider, Content } = Layout;

type MenuItem = Required<MenuProps>['items'][number];

const menuItems: MenuItem[] = [
  {
    key: '/',
    icon: <HomeOutlined />,
    label: '首页',
  },
  {
    key: 'apiary',
    icon: <DatabaseOutlined />,
    label: '蜂场管理',
    children: [
      { key: '/apiary/list', label: '蜂场列表' },
      { key: '/apiary/map', label: '蜂场地图' },
    ],
  },
  {
    key: 'hive',
    icon: <DatabaseOutlined />,
    label: '蜂箱管理',
    children: [
      { key: '/hive/list', label: '蜂箱列表' },
      { key: '/hive/health', label: '健康看板' },
    ],
  },
  {
    key: 'inspection',
    icon: <FileTextOutlined />,
    label: '巡检管理',
    children: [
      { key: '/inspection/form', label: '巡检录入' },
      { key: '/inspection/history', label: '巡检历史' },
    ],
  },
  {
    key: 'harvest',
    icon: <FileTextOutlined />,
    label: '采蜜管理',
    children: [
      { key: '/harvest/list', label: '采蜜记录' },
      { key: '/harvest/quality', label: '质检录入' },
    ],
  },
  {
    key: '/product/list',
    icon: <DatabaseOutlined />,
    label: '产品管理',
  },
  {
    key: '/trace',
    icon: <QrcodeOutlined />,
    label: '溯源查询',
  },
  {
    key: '/alerts',
    icon: <BellOutlined />,
    label: '健康预警',
  },
  {
    key: '/calendar',
    icon: <CalendarOutlined />,
    label: '花期日历',
  },
  {
    key: '/stats',
    icon: <BarChartOutlined />,
    label: '数据统计',
  },
];

const App: React.FC = () => {
  const [collapsed, setCollapsed] = useState(false);
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  const handleMenuClick: MenuProps['onClick'] = (e) => {
    window.location.hash = e.key;
  };

  return (
    <BrowserRouter>
      <Layout style={{ minHeight: '100vh' }}>
        <Sider
          collapsible
          collapsed={collapsed}
          onCollapse={(value) => setCollapsed(value)}
          theme="light"
          style={{
            overflow: 'auto',
            height: '100vh',
            position: 'fixed',
            left: 0,
            top: 0,
            bottom: 0,
          }}
        >
          <div
            style={{
              height: 64,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontSize: collapsed ? 12 : 18,
              fontWeight: 'bold',
              color: '#52c41a',
            }}
          >
            {collapsed ? '蜂' : '蜜蜂养殖系统'}
          </div>
          <Menu
            theme="light"
            mode="inline"
            defaultSelectedKeys={['/']}
            items={menuItems}
            onClick={handleMenuClick}
          />
        </Sider>
        <Layout style={{ marginLeft: collapsed ? 80 : 200 }}>
          <Header
            style={{
              padding: '0 24px',
              background: colorBgContainer,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
              position: 'sticky',
              top: 0,
              zIndex: 1,
            }}
          >
            <div style={{ fontSize: 18, fontWeight: 'bold' }}>蜜蜂养殖巡检与溯源系统</div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
              <BellOutlined style={{ fontSize: 18, cursor: 'pointer' }} />
              <span>养蜂人</span>
            </div>
          </Header>
          <Content
            style={{
              margin: '24px 16px',
              padding: 24,
              minHeight: 280,
              background: colorBgContainer,
              borderRadius: borderRadiusLG,
            }}
          >
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/apiary/list" element={<ApiaryList />} />
              <Route path="/apiary/map" element={<ApiaryMap />} />
              <Route path="/hive/list" element={<HiveList />} />
              <Route path="/hive/health" element={<HiveHealth />} />
              <Route path="/inspection/form" element={<InspectionForm />} />
              <Route path="/inspection/history" element={<InspectionHistory />} />
              <Route path="/harvest/list" element={<HarvestList />} />
              <Route path="/harvest/quality" element={<QualityTestForm />} />
              <Route path="/product/list" element={<ProductList />} />
              <Route path="/trace" element={<TracePage />} />
              <Route path="/trace/:code" element={<TracePage />} />
              <Route path="/alerts" element={<HealthAlertList />} />
              <Route path="/calendar" element={<FlowerCalendar />} />
              <Route path="/stats" element={<StatisticsPage />} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </Content>
        </Layout>
      </Layout>
    </BrowserRouter>
  );
};

export default App;
