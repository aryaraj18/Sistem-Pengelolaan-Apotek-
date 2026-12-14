
<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error | Apotek Management</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>

<body class="min-h-screen bg-slate-100 flex items-center justify-center p-5">
    <div class="max-w-lg w-full bg-white rounded-2xl shadow-lg p-8 text-center">
        <div class="w-20 h-20 bg-red-100 text-red-600 rounded-full flex items-center justify-center text-4xl font-bold mx-auto">!</div>

        <h1 class="text-2xl font-bold text-slate-800 mt-6">
            Terjadi Kesalahan
        </h1>

        <p class="text-slate-500 mt-3 leading-relaxed">
            Permintaan Anda tidak dapat diproses.
            Silakan periksa kembali data yang dimasukkan.
        </p>

        <div class="bg-red-50 border border-red-200 text-red-700 text-sm rounded-lg p-4 mt-6 text-left break-words">
            ${error}
        </div>

        <div class="flex flex-col sm:flex-row justify-center gap-3 mt-8">
            <button onclick="history.back()" class="bg-slate-200 hover:bg-slate-300 text-slate-700 font-medium px-6 py-3 rounded-lg transition">
                Kembali
            </button>

            <a href="${pageContext.request.contextPath}/reports" class="bg-emerald-600 hover:bg-emerald-700 text-white font-medium px-6 py-3 rounded-lg transition">
                Dashboard
            </a>
        </div>

        <p class="text-xs text-slate-400 mt-8">
            Apotek Management System
        </p>
    </div>
</body>
</html>
