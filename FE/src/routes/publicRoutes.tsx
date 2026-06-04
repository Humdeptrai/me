import LandingPage from "../pages/customer/Home/LandingPage";
import AboutUs from "../pages/customer/AboutUs/AboutUs";
import ConfirmRegister from "../pages/customer/Auth/ConfirmRegister";
import ResetPassword from "../pages/customer/Auth/ResetPassword";
import WalletPage from "../pages/customer/Wallet/WalletPage";
import WalletHistoryPage from "../pages/customer/Wallet/WalletHistoryPage";
import WalletPromotion from "../pages/customer/Wallet/WalletPromotion";

export const publicRoutes = [
  {
    index: true,
    element: <LandingPage />,
    handle: { breadcrumb: "Trang chủ" },
  },
  {
    path: "home",
    element: <LandingPage />,
    handle: { breadcrumb: "Trang chủ" },
  },
  {
    path: "landing",
    element: <LandingPage />,
    handle: { breadcrumb: "Trang chủ" },
  },
  {
    path: "about-us",
    element: <AboutUs />,
    handle: { breadcrumb: "Về chúng tôi" },
  },
  {
    path: "register/confirm",
    element: <ConfirmRegister />,
    handle: { breadcrumb: "Xác nhận tài khoản" },
  },
  {
    path: "reset-password",
    element: <ResetPassword />,
    handle: { breadcrumb: "Đặt lại mật khẩu" },
  },
  {
    path: "wallet",
    element: <WalletPage />,
    handle: { breadcrumb: "Ví cá nhân" },
  },
  {
    path: "wallet/history",
    element: <WalletHistoryPage />,
    handle: { breadcrumb: "Lịch sử giao dịch" },
  },
  {
    path: "wallet/promotion",
    element: <WalletPromotion />,
    handle: { breadcrumb: "Khuyến mãi" },
  },
];
