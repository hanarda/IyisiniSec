import React, { useState } from "react";
import Navbar from "../components/Navbar";
import Sidebar from "../components/Sidebar";
import ToastNotification from "../components/ToastNotification";

type Props = {
	children?: React.ReactNode;
};

const AdminLayout: React.FC<Props> = ({ children }) => {
	const [sidebarOpen, setSidebarOpen] = useState(false);

	return (
		<div className="min-h-screen bg-neutral text-text">
			<Sidebar open={sidebarOpen} onClose={() => setSidebarOpen(false)} />
			<div className="flex w-full">
				<div className="flex-1 md:pl-64 flex flex-col">
					<Navbar title="İyisini Seç" notifications={3} onToggleSidebar={() => setSidebarOpen(true)} />

					<main className="flex-1 p-6">{children}</main>
				</div>
			</div>
			
			{/* Global Toast Notifications from WebSocket */}
			<ToastNotification />
		</div>
	);
};

export default AdminLayout;
