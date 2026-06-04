import React, { useEffect, useState } from "react";
import { useSearchParams, useNavigate } from "react-router-dom";
import { Result, Button, Spin } from "antd";
import type { AxiosError } from "axios";
import authService from "../../../services/authService";
import { useI18n } from "../../../components/Language/useI18n";

const ConfirmRegister: React.FC = () => {
  const t = useI18n();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const [status, setStatus] = useState<"loading" | "success" | "error">(
    "loading",
  );
  const [errorMsg, setErrorMsg] = useState("");

  const email = searchParams.get("email");
  const otp = searchParams.get("otp");

  useEffect(() => {
    if (!email || !otp) {
      setStatus("error");
      setErrorMsg("Invalid verification link.");
      return;
    }

    let cancelled = false;

    const verify = async () => {
      try {
        await authService.registerConfirm(email, otp);
        if (!cancelled) setStatus("success");
      } catch (error: unknown) {
        if (cancelled) return;
        const axiosError = error as AxiosError<{ message?: string }>;
        setErrorMsg(axiosError.response?.data?.message || "");
        setStatus("error");
      }
    };

    verify();
    return () => { cancelled = true; };
  }, [email, otp]);

  return (
    <div
      style={{
        height: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        background: "#EDF5E1",
      }}
    >
      {status === "loading" && (
        <div style={{ textAlign: "center" }}>
          <Spin size="large" />
          <p style={{ marginTop: 16, fontSize: "15px" }}>
            {t("auth.confirmLoading")}
          </p>
        </div>
      )}

      {status === "success" && (
        <Result
          status="success"
          title={t("auth.confirmSuccessTitle")}
          subTitle={t("auth.confirmSuccessSubtitle")}
          extra={[
            <Button type="primary" key="home" onClick={() => navigate("/")}>
              {t("auth.backToHome") ?? "Về trang chủ"}
            </Button>,
          ]}
        />
      )}

      {status === "error" && (
        <Result
          status="error"
          title={t("auth.confirmErrorTitle")}
          subTitle={errorMsg || t("auth.confirmErrorSubtitle")}
          extra={[
            <Button key="register" onClick={() => navigate("/")}>
              {t("auth.registerNow") ?? "Register again"}
            </Button>,
            <Button type="primary" key="home" onClick={() => navigate("/")}>
              {t("auth.backToHome") ?? "Quay lại trang chủ"}
            </Button>,
          ]}
        />
      )}
    </div>
  );
};

export default ConfirmRegister;
