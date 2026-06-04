import { Outlet } from "react-router-dom";
import HeaderComponent from "./Header";
import ChatBubble from "../../../pages/customer/Chat/ChatBubble";
import "react-toastify/dist/ReactToastify.css";

function RootLayout() {
  return (
    <div className="min-h-screen flex flex-col">
      <HeaderComponent />
      <main className="flex-1">
        <Outlet />
      </main>
      <ChatBubble />
    </div>
  );
}

export default RootLayout;
