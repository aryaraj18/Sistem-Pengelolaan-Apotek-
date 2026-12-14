
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Apotek Management</title>

    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>

<body class="min-h-screen bg-slate-100 flex items-center justify-center p-4">
    <div class="w-full max-w-5xl bg-white rounded-2xl shadow-xl overflow-hidden grid md:grid-cols-2">
        <div class="bg-gradient-to-br from-emerald-700 to-teal-900 p-10 text-white flex flex-col justify-between min-h-[400px]">
            <div>
                <div class="w-14 h-14 rounded-xl bg-white/15 flex items-center justify-center text-3xl">+</div>

                <h1 class="text-3xl font-bold mt-8">
                    Apotek Management
                </h1>

                <p class="text-emerald-100 mt-3 leading-relaxed">
                    Sistem pengelolaan apotek untuk membantu mengatur
                    data obat, persediaan, transaksi, dan laporan.
                </p>
            </div>

            <div class="text-sm text-emerald-100">
                Apotek Management System
                <p class="mt-1">Management made simpler.</p>
            </div>
        </div>

        <div class="p-8 md:p-12 flex flex-col justify-center">
            <div class="mb-8">
                <p class="text-sm font-semibold text-emerald-600">
                    SELAMAT DATANG
                </p>

                <h2 class="text-3xl font-bold text-slate-800 mt-2">
                    Login Akun
                </h2>

                <p class="text-slate-500 mt-2">
                    Silakan masukkan username dan password.
                </p>
            </div>


            <c:if test="${not empty error}">
                <div class="bg-red-50 border border-red-200 text-red-700 rounded-lg p-3 mb-5 text-sm">
                    ${error}
                </div>
            </c:if>

            <c:if test="${not empty param.registered}">
                <div class="bg-emerald-50 border border-emerald-200 text-emerald-700 rounded-lg p-3 mb-5 text-sm">
                    Registrasi berhasil. Silakan login.
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/login" method="post">
                <div class="mb-5">

                    <label class="block text-sm font-medium text-slate-700 mb-2">
                        Username
                    </label>

                    <input
                        type="text"
                        name="username"
                        placeholder="Masukkan username"
                        required
                        class="w-full px-4 py-3 border border-slate-300 rounded-lg outline-none focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500"
                    >
                </div>

                <div class="mb-6">
                    <label class="block text-sm font-medium text-slate-700 mb-2">
                        Password
                    </label>

                    <input
                        type="password"
                        name="password"
                        placeholder="Masukkan password"
                        required
                        class="w-full px-4 py-3 border border-slate-300 rounded-lg outline-none focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500"
                    >
                </div>

                <button type="submit" class="w-full bg-emerald-600 hover:bg-emerald-700 text-white font-semibold py-3 rounded-lg transition">
                    Login
                </button>
            </form>

            <div class="text-center mt-6 text-sm text-slate-500">
                Belum memiliki akun?
                <a
                    href="${pageContext.request.contextPath}/register"
                    class="text-emerald-600 font-semibold hover:text-emerald-700"
                >
                    Daftar sekarang
                </a>
            </div>
        </div>
    </div>
</body>
</html>
