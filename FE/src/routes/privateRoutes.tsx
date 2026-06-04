import ChatBoxHome from "../pages/customer/Chat/ChatBoxHome";

export const privateRoutes = [
  {
    path: "chat",
    element: <ChatBoxHome />,
    handle: { breadcrumb: "Chat" },
  },
];
