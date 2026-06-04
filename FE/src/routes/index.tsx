import { createBrowserRouter } from "react-router-dom";
import RootLayout from "../components/layout/customer/RootLayout";
import NotFoundPage from "../pages/customer/NotFound/NotFoundPage";
import { publicRoutes } from "./publicRoutes";
import { privateRoutes } from "./privateRoutes";
import { adminRoutes } from "./adminRoutes";

export const router = createBrowserRouter([
  {
    path: "/",
    element: <RootLayout />,
    handle: { breadcrumb: "Trang chủ" },
    children: [
      ...publicRoutes,
      ...privateRoutes,
      {
        path: "admin",
        element: <NotFoundPage />,
        handle: { breadcrumb: "Không tìm thấy" },
      },
      {
        path: "*",
        element: <NotFoundPage />,
        handle: { breadcrumb: "Không tìm thấy" },
      },
    ],
  },
  ...adminRoutes,
]);
