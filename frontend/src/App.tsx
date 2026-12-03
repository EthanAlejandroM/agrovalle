import type { ReactNode } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";

import HomePage from "./pages/HomePage";
import LoginPage from "./pages/auth/LoginPage";
import SignupPage from "./pages/auth/SignupPage";
import FarmerHomePage from "./pages/farmer/FarmerHomePage";
import FarmerInventoryPage from "./pages/farmer/FarmerInventoryPage";
import EditProductPage from "./pages/farmer/EditProductPage";
import ProductDetailPage from "./pages/farmer/ProductDetailPage";
import PublishProductPage from "./pages/farmer/PublishProductPage";
import { getSession } from "./utils/session";

// Solo deja pasar con un token vigente.
const Private = ({ children }: { children: ReactNode }) =>
    getSession() ? children : <Navigate to="/login" replace />;

// Si ya hay sesión, login y registro no tienen sentido.
const Public = ({ children }: { children: ReactNode }) =>
    getSession() ? <Navigate to="/inicio" replace /> : children;

// El inicio depende del rol: agricultores ven su panel, compradores la pantalla provisional.
function Inicio() {
    return getSession()?.rol === "AGRICULTOR" ? <FarmerHomePage /> : <HomePage />;
}

// Solo el agricultor tiene inventario y publica productos; cualquier otro rol vuelve al inicio.
const SoloAgricultor = ({ children }: { children: ReactNode }) =>
    getSession()?.rol === "AGRICULTOR" ? children : <Navigate to="/inicio" replace />;

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Navigate to="/login" replace />} />
                <Route path="/login" element={<Public><LoginPage /></Public>} />
                <Route path="/signup" element={<Public><SignupPage /></Public>} />
                <Route path="/inicio" element={<Private><Inicio /></Private>} />
                <Route path="/inventario"
                    element={<Private><SoloAgricultor><FarmerInventoryPage /></SoloAgricultor></Private>} />
                <Route path="/inventario/publicar"
                    element={<Private><SoloAgricultor><PublishProductPage /></SoloAgricultor></Private>} />
                <Route path="/inventario/:idProducto/editar"
                    element={<Private><SoloAgricultor><EditProductPage /></SoloAgricultor></Private>} />
                <Route path="/productos/:idProducto" element={<Private><ProductDetailPage /></Private>} />
                <Route path="*" element={<Navigate to="/login" replace />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;
