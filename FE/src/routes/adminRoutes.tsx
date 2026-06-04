import React from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import AdminPage from "../pages/admin/Home/AdminPage";
import LoginAdmin from "../pages/admin/Home/LoginAdmin";
import UserPage from "../pages/admin/Users/UserPage";

interface ProtectedAdminRouteProps {
  children: React.ReactNode;
}

export const ProtectedAdminRoute: React.FC<ProtectedAdminRouteProps> = ({
  children,
}) => {
  const { user, isLoading } = useAuth();
  const location = useLocation();

  // 1. If AuthProvider is loading -> Show Loading
  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-screen bg-gray-100">
        <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  // 2. Check Role
  const isAdmin =
    user && (user.role === "ADMIN");

  if (!isAdmin) {
    // If not Admin -> Redirect to Login Admin
    return <Navigate to="/admin/login" state={{ from: location }} replace />;
  }

  // 3. If OK -> Render Admin page
  return <>{children}</>;
};

export const adminRoutes = [
  {
    path: "/admin/login",
    element: <LoginAdmin />,
  },
  {
    path: "/admin",
    element: (
      <ProtectedAdminRoute>
        <AdminPage />
      </ProtectedAdminRoute>
    ),
    children: [
      {
        index: true,
        element: (
          <div className="p-6">
            <h1
              className="text-2xl font-bold mb-4"
              style={{ color: "inherit" }}
            >
              Dashboard
            </h1>
            <p style={{ color: "inherit" }}>
              Chào mừng đến với trang quản trị!
            </p>
          </div>
        ),
      },
      {
        path: "customers",
        element: <UserPage />,
      },
    ],
  },
];
