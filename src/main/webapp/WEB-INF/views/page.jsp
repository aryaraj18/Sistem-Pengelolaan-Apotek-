
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="id_ID"/>

<!DOCTYPE html>
<html lang="id">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Apotek Management</title>
        <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
        <style>
            @media print {
                aside, header, footer, .no-print {
                    display: none !important;
                }
                body {
                    background: white !important;
                }
            }
        </style>
    </head>

    <body class="bg-slate-100 text-slate-800 min-h-screen">
        <div class="min-h-screen flex flex-col md:flex-row">

            <!-- SIDEBAR -->
            <aside class="w-full md:w-64 bg-emerald-950 text-white flex-shrink-0">
                <div class="p-6 border-b border-emerald-800">
                    <div class="flex items-center gap-3">
                        <div class="w-10 h-10 rounded-lg bg-emerald-500 flex items-center justify-center text-xl font-bold">
                            +
                        </div>

                        <div>
                            <h1 class="font-bold text-lg">Apotek System</h1>
                            <p class="text-xs text-emerald-300">Management Dashboard</p>
                        </div>
                    </div>
                </div>

                <nav class="p-4 space-y-2">
                    <p class="text-xs font-semibold uppercase text-emerald-400 px-3 mb-3">
                        Menu Utama
                    </p>

                    <a href="${pageContext.request.contextPath}/reports"
                       class="block px-4 py-3 rounded-lg hover:bg-emerald-800 transition">
                        Dashboard
                    </a>

                    <a href="${pageContext.request.contextPath}/catalog"
                       class="block px-4 py-3 rounded-lg hover:bg-emerald-800 transition">
                        Data Obat
                    </a>

                    <a href="${pageContext.request.contextPath}/inventory"
                       class="block px-4 py-3 rounded-lg hover:bg-emerald-800 transition">
                        Inventory
                    </a>

                    <a href="${pageContext.request.contextPath}/pos"
                       class="block px-4 py-3 rounded-lg hover:bg-emerald-800 transition">
                        Point of Sale
                    </a>

                    <a href="${pageContext.request.contextPath}/sales"
                       class="block px-4 py-3 rounded-lg hover:bg-emerald-800 transition">
                        Riwayat Transaksi
                    </a>

                    <p class="text-xs font-semibold uppercase text-emerald-400 px-3 pt-6 mb-3">
                        Administrasi
                    </p>

                    <a href="${pageContext.request.contextPath}/admin/staff"
                       class="block px-4 py-3 rounded-lg hover:bg-emerald-800 transition">
                        Data Staff
                    </a>

                    <a href="${pageContext.request.contextPath}/logout"
                       class="block px-4 py-3 rounded-lg text-red-300 hover:bg-red-900 transition">
                        Logout
                    </a>
                </nav>
            </aside>

            <!-- MAIN CONTENT -->
            <div class="flex-1 min-w-0">
                <header class="bg-white border-b border-slate-200 px-6 py-5">
                    <div class="max-w-7xl mx-auto flex items-center justify-between">
                        <div>
                            <p class="text-sm text-slate-500">
                                Apotek Management System
                            </p>

                            <h2 class="font-semibold text-lg">
                                Sistem Pengelolaan Apotek
                            </h2>
                        </div>

                        <div class="hidden sm:block text-sm text-slate-500">
                            Management Panel
                        </div>
                    </div>
                </header>

                <main class="max-w-7xl mx-auto p-4 md:p-8">

                    <!-- ERROR MESSAGE -->
                    <c:if test="${not empty error}">

                        <div class="mb-6 bg-red-50 border border-red-200 text-red-700 p-4 rounded-xl">
                            ${error}
                        </div>

                    </c:if>

                    <!-- REGISTER -->
                    <c:if test="${pageName eq 'register'}">
                        <div class="max-w-2xl mx-auto bg-white p-6 md:p-8 rounded-2xl shadow-sm">
                            <h3 class="text-2xl font-bold mb-2">
                                Registrasi Member
                            </h3>

                            <p class="text-slate-500 mb-8">
                                Buat akun baru untuk menggunakan sistem.
                            </p>

                            <form action="${pageContext.request.contextPath}/register" method="post">
                                <div class="space-y-5">
                                    <div>
                                        <label class="block text-sm font-medium mb-2">Username</label>
                                        <input type="text" name="username" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-emerald-500 outline-none">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Password</label>
                                        <input type="password" name="password" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-emerald-500 outline-none">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Nama Lengkap</label>
                                        <input type="text" name="name" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-emerald-500 outline-none">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Nomor Telepon</label>
                                        <input type="text" name="phone"
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3 focus:ring-2 focus:ring-emerald-500 outline-none">
                                    </div>
                                </div>

                                <button type="submit"
                                        class="mt-8 w-full bg-emerald-600 hover:bg-emerald-700 text-white font-semibold py-3 rounded-lg">
                                    Daftar
                                </button>
                            </form>
                        </div>
                    </c:if>

                    <!-- STAFF LIST -->
                    <c:if test="${pageName eq 'staff-list'}">
                        <div class="flex flex-wrap justify-between items-center gap-4 mb-6">
                            <div>
                                <h3 class="text-2xl font-bold">Data Staff</h3>
                                <p class="text-slate-500 mt-1">Kelola akun admin dan kasir.</p>
                            </div>

                            <a href="${pageContext.request.contextPath}/admin/staff/new"
                               class="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg font-medium">
                                + Tambah Staff
                            </a>
                        </div>

                        <div class="bg-white rounded-xl shadow-sm overflow-hidden">
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50 text-slate-600">
                                        <tr>
                                            <th class="p-4">Username</th>
                                            <th class="p-4">Nama</th>
                                            <th class="p-4">Role</th>
                                            <th class="p-4">Status</th>
                                            <th class="p-4">Aksi</th>
                                        </tr>
                                    </thead>

                                    <tbody class="divide-y divide-slate-100">
                                        <c:forEach items="${users}" var="u">
                                            <tr class="hover:bg-slate-50">
                                                <td class="p-4 font-medium">${u.username}</td>
                                                <td class="p-4">${u.name}</td>
                                                <td class="p-4">${u.role}</td>
                                                <td class="p-4">

                                                    <c:choose>
                                                        <c:when test="${u.active}">
                                                            <span class="px-3 py-1 rounded-full bg-emerald-100 text-emerald-700 text-xs font-semibold">
                                                                Aktif
                                                            </span>
                                                        </c:when>

                                                        <c:otherwise>
                                                            <span class="px-3 py-1 rounded-full bg-red-100 text-red-700 text-xs font-semibold">
                                                                Nonaktif
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>

                                                <td class="p-4">
                                                    <form method="post"
                                                          action="${pageContext.request.contextPath}/admin/staff/${u.id}/toggle">

                                                        <button type="submit"
                                                                class="text-emerald-700 hover:underline font-medium">
                                                            Ubah Status
                                                        </button>
                                                    </form>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- STAFF FORM -->
                    <c:if test="${pageName eq 'staff-form'}">
                        <div class="max-w-2xl bg-white p-6 md:p-8 rounded-2xl shadow-sm">

                            <h3 class="text-2xl font-bold mb-2">Tambah Staff</h3>
                            <p class="text-slate-500 mb-8">Masukkan informasi akun staff baru.</p>

                            <form action="${pageContext.request.contextPath}/admin/staff" method="post">
                                <div class="space-y-5">
                                    <div>
                                        <label class="block text-sm font-medium mb-2">Username</label>
                                        <input type="text" name="username" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Password</label>
                                        <input type="password" name="password" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Nama</label>
                                        <input type="text" name="name" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Telepon</label>
                                        <input type="text" name="phone"
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Role</label>
                                        <select name="role" required class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                            <option value="KASIR">Kasir</option>
                                            <option value="ADMIN">Admin</option>
                                        </select>
                                    </div>
                                </div>

                                <button type="submit"
                                        class="mt-8 bg-emerald-600 hover:bg-emerald-700 text-white px-6 py-3 rounded-lg">
                                    Simpan Staff
                                </button>
                            </form>
                        </div>
                    </c:if>

                    <!-- CATALOG LIST -->
                    <c:if test="${pageName eq 'catalog/list'}">
                        <div class="flex flex-wrap items-center justify-between gap-4 mb-6">
                            <div>
                                <h3 class="text-2xl font-bold">Data Obat</h3>
                                <p class="text-slate-500 mt-1">Daftar obat yang tersedia di apotek.</p>
                            </div>

                            <a href="${pageContext.request.contextPath}/catalog/new"
                               class="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg">
                                + Tambah Obat
                            </a>
                        </div>

                        <form method="get" action="${pageContext.request.contextPath}/catalog" class="bg-white p-4 rounded-xl shadow-sm mb-6 flex flex-col sm:flex-row gap-3">
                            <input type="text" name="query" value="${query}" placeholder="Cari kode, nama, atau kategori obat..." class="flex-1 border border-slate-300 rounded-lg px-4 py-3">

                            <button type="submit"
                                    class="bg-emerald-600 hover:bg-emerald-700 text-white px-6 py-3 rounded-lg">
                                Cari Obat
                            </button>
                        </form>


                        <div class="bg-white rounded-xl shadow-sm overflow-hidden">
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50 text-slate-600">
                                        <tr>
                                            <th class="p-4">Kode</th>
                                            <th class="p-4">Nama Obat</th>
                                            <th class="p-4">Kategori</th>
                                            <th class="p-4">Harga</th>
                                            <th class="p-4">Aksi</th>
                                        </tr>
                                    </thead>

                                    <tbody class="divide-y divide-slate-100">
                                        <c:forEach items="${medicines}" var="m">
                                            <tr class="hover:bg-slate-50">
                                                <td class="p-4">${m.code}</td>
                                                <td class="p-4 font-medium">
                                                    ${m.name}
                                                    <c:if test="${not m.active}">
                                                        <span class="ml-2 px-2 py-1 rounded bg-red-100 text-red-700 text-xs">Nonaktif</span>
                                                    </c:if>
                                                </td>
                                                <td class="p-4">${m.category}</td>
                                                <td class="p-4">Rp ${m.sellPrice}</td>
                                                <td class="p-4 whitespace-nowrap">

                                                    <a href="${pageContext.request.contextPath}/catalog/${m.id}"
                                                       class="text-emerald-700 hover:underline">
                                                        Detail
                                                    </a>

                                                    <span class="text-slate-300 mx-1">|</span>

                                                    <a href="${pageContext.request.contextPath}/catalog/${m.id}/edit"
                                                       class="text-blue-600 hover:underline">
                                                        Edit
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- CATALOG FORM -->
                    <c:if test="${pageName eq 'catalog/form'}">
                        <div class="max-w-3xl bg-white rounded-2xl shadow-sm p-6 md:p-8">
                            <h3 class="text-2xl font-bold mb-2">Form Obat</h3>
                            <p class="text-slate-500 mb-8">Lengkapi informasi obat.</p>

                            <c:choose>
                                <c:when test="${empty medicine.id}">
                                    <c:set var="medicineAction" value="/catalog"/>
                                </c:when>

                                <c:otherwise>
                                    <c:set var="medicineAction" value="/catalog/${medicine.id}"/>
                                </c:otherwise>
                            </c:choose>

                            <form action="${pageContext.request.contextPath}${medicineAction}" method="post">
                                <div class="grid grid-cols-1 md:grid-cols-2 gap-5">
                                    <div>
                                        <label class="block text-sm font-medium mb-2">Kode Obat</label>
                                        <input type="text" name="code" value="${medicine.code}" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Nama Obat</label>
                                        <input type="text" name="name" value="${medicine.name}" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Kategori</label>
                                        <input type="text" name="category" value="${medicine.category}" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Satuan</label>
                                        <input type="text" name="unit" value="${medicine.unit}" required
                                               class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Harga Jual</label>
                                        <input type="number" step="0.01" min="0" name="sellPrice" value="${medicine.sellPrice}" required class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Minimum Stok</label>
                                        <input type="number" min="0" name="minimumStock" value="${medicine.minimumStock}" required class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>
                                </div>

                                <div class="mt-5">
                                    <label class="block text-sm font-medium mb-2">Deskripsi</label>
                                    <textarea name="description" rows="4" class="w-full border border-slate-300 rounded-lg px-4 py-3">${medicine.description}</textarea>
                                </div>

                                <div class="flex gap-3 mt-8">

                                    <button type="submit" class="bg-emerald-600 hover:bg-emerald-700 text-white px-6 py-3 rounded-lg">
                                        Simpan
                                    </button>

                                    <a href="${pageContext.request.contextPath}/catalog" class="bg-slate-200 hover:bg-slate-300 px-6 py-3 rounded-lg">
                                        Kembali
                                    </a>
                                </div>
                            </form>
                        </div>
                    </c:if>

                    <!-- CATALOG DETAIL -->
                    <c:if test="${pageName eq 'catalog/detail'}">
                        <div class="max-w-3xl bg-white rounded-2xl shadow-sm p-6 md:p-8">
                            <h3 class="text-2xl font-bold mb-6">Detail Obat</h3>
                            <div class="grid grid-cols-1 sm:grid-cols-2 gap-6">
                                <div>
                                    <p class="text-sm text-slate-500">Kode Obat</p>
                                    <p class="font-semibold mt-1">${medicine.code}</p>
                                </div>

                                <div>
                                    <p class="text-sm text-slate-500">Nama Obat</p>
                                    <p class="font-semibold mt-1">${medicine.name}</p>
                                </div>

                                <div>
                                    <p class="text-sm text-slate-500">Kategori</p>
                                    <p class="font-semibold mt-1">${medicine.category}</p>
                                </div>

                                <div>
                                    <p class="text-sm text-slate-500">Satuan</p>
                                    <p class="font-semibold mt-1">${medicine.unit}</p>
                                </div>

                                <div>
                                    <p class="text-sm text-slate-500">Harga Jual</p>
                                    <p class="font-semibold mt-1">Rp ${medicine.sellPrice}</p>
                                </div>

                                <div>
                                    <p class="text-sm text-slate-500">Minimum Stok</p>
                                    <p class="font-semibold mt-1">${medicine.minimumStock}</p>
                                </div>
                            </div>

                            <div class="mt-6">
                                <p class="text-sm text-slate-500">Deskripsi</p>
                                <p class="mt-1">${medicine.description}</p>
                            </div>

                            <div class="flex flex-wrap gap-3 mt-8">

                                <a href="${pageContext.request.contextPath}/catalog/${medicine.id}/edit"
                                   class="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg">
                                    Edit Obat
                                </a>

                                <c:if test="${sessionScope.loggedInUser.role eq 'ADMIN'}">
                                    <form method="post" action="${pageContext.request.contextPath}/catalog/${medicine.id}/remove">
                                        <button type="submit"
                                                onclick="return confirm('Hapus obat beserta stoknya? Tidak bisa dibatalkan.')"
                                                class="bg-red-600 hover:bg-red-700 text-white px-5 py-3 rounded-lg">
                                            Delete
                                        </button>
                                    </form>
                                </c:if>

                                <c:if test="${medicine.active}">
                                    <form method="post" action="${pageContext.request.contextPath}/catalog/${medicine.id}/delete">
                                        <button type="submit"
                                                onclick="return confirm('Nonaktifkan obat ini?')"
                                                class="bg-red-100 hover:bg-red-200 text-red-700 px-5 py-3 rounded-lg">
                                            Nonaktifkan
                                        </button>
                                    </form>
                                </c:if>

                                <c:if test="${not medicine.active}">
                                    <form method="post" action="${pageContext.request.contextPath}/catalog/${medicine.id}/activate">
                                        <button type="submit"
                                                class="bg-blue-600 hover:bg-blue-700 text-white px-5 py-3 rounded-lg">
                                            Aktifkan
                                        </button>
                                    </form>
                                </c:if>

                            </div>
                        </div>
                    </c:if>

                    <!-- INVENTORY OVERVIEW -->
                    <c:if test="${pageName eq 'inventory/overview'}">
                        <div class="flex flex-wrap justify-between items-center gap-4 mb-6">

                            <div>
                                <h3 class="text-2xl font-bold">Inventory</h3>
                                <p class="text-slate-500 mt-1">Pantau seluruh batch persediaan obat.</p>
                            </div>

                            <a href="${pageContext.request.contextPath}/inventory/receive" class="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg">
                                + Terima Stok
                            </a>
                        </div>

                        <div class="bg-white rounded-xl shadow-sm overflow-hidden">
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50 text-slate-600">
                                        <tr>
                                            <th class="p-4">ID Batch</th>
                                            <th class="p-4">ID Obat</th>
                                            <th class="p-4">Jumlah Stok</th>
                                            <th class="p-4">Tanggal Masuk</th>
                                            <th class="p-4">Kedaluwarsa</th>
                                            <th class="p-4">Aksi</th>
                                        </tr>
                                    </thead>

                                    <tbody class="divide-y divide-slate-100">
                                        <c:forEach items="${batches}" var="b">
                                            <tr class="hover:bg-slate-50">
                                                <td class="p-4 font-medium">${b.idBatch}</td>
                                                <td class="p-4">${b.idObat}</td>
                                                <td class="p-4">${b.jumlahStok}</td>
                                                <td class="p-4">${b.tanggalMasuk}</td>
                                                <td class="p-4">${b.tanggalKedaluwarsa}</td>
                                                <td class="p-4 whitespace-nowrap">
                                                    <a href="${pageContext.request.contextPath}/inventory/batches?id=${b.idObat}" class="text-emerald-700 hover:underline">
                                                        Lihat Batch
                                                    </a>

                                                    <span class="text-slate-300 mx-1">|</span>

                                                    <a href="${pageContext.request.contextPath}/inventory/history?id=${b.idObat}" class="text-blue-600 hover:underline">
                                                        Histori
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- INVENTORY RECEIVE -->
                    <c:if test="${pageName eq 'inventory/receive'}">
                        <div class="max-w-2xl bg-white rounded-2xl shadow-sm p-6 md:p-8">
                            <h3 class="text-2xl font-bold mb-2">Penerimaan Stok</h3>
                            <p class="text-slate-500 mb-8">
                                Masukkan stok obat baru ke dalam inventory.
                            </p>

                            <form action="${pageContext.request.contextPath}/inventory/receive"
                                  method="post">

                                <div class="space-y-5">
                                    <div>
                                        <label class="block text-sm font-medium mb-2">Pilih Obat</label>
                                        <select name="idObat" required class="w-full border border-slate-300 rounded-lg px-4 py-3">

                                            <c:forEach items="${medicines}" var="m">
                                                <option value="${m.id}">
                                                    ${m.name}
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Jumlah Stok</label>
                                        <input type="number" name="quantity" min="1" required class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Tanggal Kedaluwarsa</label>
                                        <input type="date" name="expiry" class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>
                                </div>

                                <button type="submit" class="mt-8 bg-emerald-600 hover:bg-emerald-700 text-white px-6 py-3 rounded-lg">
                                    Simpan Stok
                                </button>
                            </form>
                        </div>
                    </c:if>

                    <!-- INVENTORY BATCHES -->
                    <c:if test="${pageName eq 'inventory/batches'}">
                        <div class="mb-6">
                            <h3 class="text-2xl font-bold">Batch Obat</h3>
                            <p class="text-slate-500 mt-1">${medicine.name}</p>
                        </div>

                        <div class="bg-white rounded-xl shadow-sm overflow-hidden">
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50 text-slate-600">
                                        <tr>
                                            <th class="p-4">ID Batch</th>
                                            <th class="p-4">Jumlah Stok</th>
                                            <th class="p-4">Tanggal Masuk</th>
                                            <th class="p-4">Kedaluwarsa</th>
                                        </tr>
                                    </thead>

                                    <tbody class="divide-y divide-slate-100">

                                        <c:forEach items="${batches}" var="b">
                                            <tr>
                                                <td class="p-4">${b.idBatch}</td>
                                                <td class="p-4">${b.jumlahStok}</td>
                                                <td class="p-4">${b.tanggalMasuk}</td>
                                                <td class="p-4">${b.tanggalKedaluwarsa}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- INVENTORY HISTORY -->
                    <c:if test="${pageName eq 'inventory/history'}">
                        <div class="mb-6">
                            <h3 class="text-2xl font-bold">Histori Pergerakan Stok</h3>
                            <p class="text-slate-500 mt-1">Obat: ${medicine.name}</p>
                        </div>

                        <div class="bg-white rounded-xl shadow-sm overflow-hidden">
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50 text-slate-600">
                                        <tr>
                                            <th class="p-4">ID Movement</th>
                                            <th class="p-4">ID Batch</th>
                                            <th class="p-4">Perubahan</th>
                                            <th class="p-4">Jenis</th>
                                            <th class="p-4">Alasan</th>
                                            <th class="p-4">Waktu</th>
                                        </tr>
                                    </thead>

                                    <tbody class="divide-y divide-slate-100">

                                        <c:forEach items="${history}" var="h">
                                            <tr>
                                                <td class="p-4">${h.idMovement}</td>
                                                <td class="p-4">${h.idBatch}</td>
                                                <td class="p-4">${h.perubahanJumlah}</td>
                                                <td class="p-4">${h.jenisPergerakan}</td>
                                                <td class="p-4">${h.alasan}</td>
                                                <td class="p-4">${h.dibuatPada}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- POS -->
                    <c:if test="${pageName eq 'pos/index'}">
                        <div class="mb-6">
                            <h3 class="text-2xl font-bold">Point of Sale</h3>
                            <p class="text-slate-500 mt-1">Buat transaksi penjualan obat.</p>
                        </div>

                        <div class="max-w-3xl bg-white rounded-2xl shadow-sm p-6 md:p-8">
                            <form action="${pageContext.request.contextPath}/pos/checkout" method="post">
                                <div class="space-y-6">
                                    <div>
                                        <label class="block text-sm font-medium mb-2">Pilih Obat</label>
                                        <select name="medicineId" required class="w-full border border-slate-300 rounded-lg px-4 py-3">

                                            <c:forEach items="${medicines}" var="m">
                                                <c:if test="${m.active}">
                                                    <option value="${m.id}">
                                                        ${m.name} - Rp ${m.sellPrice}
                                                    </option>
                                                </c:if>
                                            </c:forEach>
                                        </select>
                                    </div>

                                    <div>
                                        <label class="block text-sm font-medium mb-2">Jumlah Pembelian</label>
                                        <input type="number" name="quantity" min="1" value="1" required class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                    </div>

                                    <div class="border-t border-slate-200 pt-6">
                                        <h4 class="font-semibold mb-4">Informasi Pembayaran</h4>
                                        <div class="space-y-5">
                                            <div>
                                                <label class="block text-sm font-medium mb-2">
                                                    Metode Pembayaran
                                                </label>

                                                <select name="paymentMethod" required class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                                    <option value="CASH">Tunai</option>
                                                    <option value="NON_CASH">Non-Tunai</option>
                                                </select>
                                            </div>

                                            <div>
                                                <label class="block text-sm font-medium mb-2">
                                                    Uang Diterima
                                                </label>

                                                <input type="number" name="cashReceived" step="0.01" min="0" class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                            </div>

                                            <div>
                                                <label class="block text-sm font-medium mb-2">
                                                    Referensi Pembayaran
                                                </label>

                                                <input type="text" name="paymentReference" class="w-full border border-slate-300 rounded-lg px-4 py-3">
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <button type="submit"
                                        class="mt-8 w-full bg-emerald-600 hover:bg-emerald-700 text-white font-semibold py-3 rounded-lg">
                                    Proses Checkout
                                </button>
                            </form>
                        </div>
                    </c:if>

                    <!-- CHECKOUT RESULT -->
                    <c:if test="${pageName eq 'pos/checkout-result'}">
                        <div class="max-w-3xl mx-auto bg-white rounded-2xl shadow-sm p-6 md:p-8">
                            <div class="text-center mb-8">
                                <div class="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center text-3xl mx-auto">
                                    V
                                </div>

                                <h3 class="text-2xl font-bold mt-4">Transaksi Berhasil</h3>

                                <p class="text-slate-500 mt-2">
                                    Pembayaran telah berhasil diproses.
                                </p>
                            </div>

                            <div class="bg-slate-50 rounded-xl p-5 space-y-3">
                                <div class="flex justify-between gap-4">
                                    <span class="text-slate-500">Nomor Transaksi</span>
                                    <span class="font-semibold">${sale.transactionNumber}</span>
                                </div>

                                <div class="flex justify-between gap-4">
                                    <span class="text-slate-500">Tanggal</span>
                                    <span>${sale.createdAt}</span>
                                </div>

                                <div class="flex justify-between gap-4">
                                    <span class="text-slate-500">Total</span>
                                    <span class="font-bold text-emerald-700">Rp ${sale.total}</span>
                                </div>
                            </div>

                            <h4 class="font-semibold mt-8 mb-4">Detail Pembelian</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50">
                                        <tr>
                                            <th class="p-3">Nama Obat</th>
                                            <th class="p-3">Jumlah</th>
                                            <th class="p-3">Harga</th>
                                            <th class="p-3">Total</th>
                                        </tr>
                                    </thead>

                                    <tbody class="divide-y divide-slate-100">
                                        <c:forEach items="${sale.items}" var="item">
                                            <tr>
                                                <td class="p-3">${item.medicineNameSnapshot}</td>
                                                <td class="p-3">${item.quantity}</td>
                                                <td class="p-3">Rp ${item.unitPrice}</td>
                                                <td class="p-3">Rp ${item.lineTotal}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>

                            <div class="flex flex-wrap gap-3 mt-8">
                                <a href="${pageContext.request.contextPath}/sales/receipt?id=${sale.id}" class="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg">
                                    Lihat Struk
                                </a>

                                <a href="${pageContext.request.contextPath}/pos" class="bg-slate-200 hover:bg-slate-300 px-5 py-3 rounded-lg">
                                    Transaksi Baru
                                </a>
                            </div>
                        </div>
                    </c:if>

                    <!-- SALES HISTORY -->
                    <c:if test="${pageName eq 'sales/history'}">
                        <div class="mb-6">
                            <h3 class="text-2xl font-bold">Riwayat Transaksi</h3>
                            <p class="text-slate-500 mt-1">
                                Daftar transaksi penjualan apotek.
                            </p>
                        </div>

                        <form method="get" action="${pageContext.request.contextPath}/sales" class="bg-white p-5 rounded-xl shadow-sm mb-6 flex flex-wrap items-end gap-4">
                            <div>
                                <label class="block text-sm font-medium mb-2">Tanggal Mulai</label>
                                <input type="date" name="startDate" value="${startDate}" class="border border-slate-300 rounded-lg px-4 py-3">
                            </div>

                            <div>
                                <label class="block text-sm font-medium mb-2">Tanggal Akhir</label>
                                <input type="date" name="endDate" value="${endDate}" class="border border-slate-300 rounded-lg px-4 py-3">
                            </div>

                            <button type="submit" class="bg-emerald-600 hover:bg-emerald-700 text-white px-6 py-3 rounded-lg">
                                Filter
                            </button>

                        </form>

                        <div class="bg-white rounded-xl shadow-sm overflow-hidden">
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50 text-slate-600">
                                        <tr>
                                            <th class="p-4">Nomor Transaksi</th>
                                            <th class="p-4">Tanggal</th>
                                            <th class="p-4">Total</th>
                                            <th class="p-4">Aksi</th>
                                        </tr>
                                    </thead>

                                    <tbody class="divide-y divide-slate-100">
                                        <c:forEach items="${sales}" var="s">
                                            <tr class="hover:bg-slate-50">
                                                <td class="p-4 font-medium">${s.transactionNumber}</td>
                                                <td class="p-4">${s.createdAt}</td>
                                                <td class="p-4">Rp ${s.total}</td>
                                                <td class="p-4">
                                                    <a href="${pageContext.request.contextPath}/sales/detail?id=${s.id}" class="text-emerald-700 hover:underline">
                                                        Detail
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- SALES DETAIL -->
                    <c:if test="${pageName eq 'sales/detail'}">
                        <div class="max-w-3xl bg-white rounded-2xl shadow-sm p-6 md:p-8">
                            <h3 class="text-2xl font-bold mb-6">Detail Transaksi</h3>
                            <div class="space-y-3 mb-8">
                                <p>
                                    <span class="text-slate-500">Nomor Transaksi:</span>
                                    <span class="font-semibold">${sale.transactionNumber}</span>
                                </p>

                                <p>
                                    <span class="text-slate-500">Tanggal:</span>
                                    ${sale.createdAt}
                                </p>

                                <p>
                                    <span class="text-slate-500">Total:</span>
                                    <span class="font-bold text-emerald-700">Rp ${sale.total}</span>
                                </p>
                            </div>

                            <h4 class="font-semibold mb-4">Item Pembelian</h4>
                            <div class="space-y-3">
                                <c:forEach items="${sale.items}" var="item">
                                    <div class="flex flex-wrap justify-between gap-3 border-b border-slate-100 pb-3">
                                        <div>
                                            <p class="font-medium">${item.medicineNameSnapshot}</p>
                                            <p class="text-sm text-slate-500">
                                                ${item.quantity} x Rp ${item.unitPrice}
                                            </p>
                                        </div>

                                        <p class="font-semibold">
                                            Rp ${item.lineTotal}
                                        </p>
                                    </div>
                                </c:forEach>
                            </div>

                            <a href="${pageContext.request.contextPath}/sales/receipt?id=${sale.id}"
                               class="inline-block mt-8 bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg">
                                Lihat Struk
                            </a>
                        </div>
                    </c:if>

                    <!-- SALES RECEIPT -->
                    <c:if test="${pageName eq 'sales/receipt'}">
                        <div class="max-w-2xl mx-auto bg-white rounded-2xl shadow-sm p-6 md:p-8">
                            <h3 class="text-2xl font-bold mb-2">Struk Transaksi</h3>

                            <p class="text-slate-500 mb-6">
                                Bukti pembayaran transaksi apotek.
                            </p>

                            <div class="bg-slate-50 border border-slate-200 rounded-xl p-5 overflow-x-auto">
                                <pre class="font-mono text-sm whitespace-pre-wrap">${receipt}</pre>
                            </div>

                            <div class="flex gap-3 mt-6">
                                <button onclick="window.print()" class="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg">
                                    Cetak Struk
                                </button>

                                <a href="${pageContext.request.contextPath}/sales" class="bg-slate-200 hover:bg-slate-300 px-5 py-3 rounded-lg">
                                    Kembali
                                </a>
                            </div>
                        </div>
                    </c:if>

                    <!-- DASHBOARD -->
                    <c:if test="${pageName eq 'reports/dashboard'}">
                        <div class="mb-8">
                            <h3 class="text-2xl font-bold">Dashboard</h3>
                            <p class="text-slate-500 mt-1">
                                Ringkasan aktivitas operasional apotek.
                            </p>
                        </div>

                        <div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-5">
                            <div class="bg-white rounded-xl shadow-sm p-6 border-l-4 border-emerald-500">
                                <p class="text-sm text-slate-500">Total Penjualan</p>
                                <h4 class="text-2xl font-bold mt-3">
                                    Rp ${totalSales}
                                </h4>
                            </div>

                            <div class="bg-white rounded-xl shadow-sm p-6 border-l-4 border-blue-500">
                                <p class="text-sm text-slate-500">Jumlah Transaksi</p>
                                <h4 class="text-2xl font-bold mt-3">
                                    ${transactionCount}
                                </h4>
                            </div>

                            <div class="bg-white rounded-xl shadow-sm p-6 border-l-4 border-orange-500">
                                <p class="text-sm text-slate-500">Stok Rendah</p>
                                <h4 class="text-2xl font-bold mt-3">
                                    ${lowStockCount}
                                </h4>
                            </div>

                            <div class="bg-white rounded-xl shadow-sm p-6 border-l-4 border-red-500">
                                <p class="text-sm text-slate-500">Mendekati Kedaluwarsa</p>
                                <h4 class="text-2xl font-bold mt-3">
                                    ${expiringBatchCount}
                                </h4>
                            </div>
                        </div>

                        <div class="grid grid-cols-1 lg:grid-cols-2 gap-5 mt-8">
                            <div class="bg-white rounded-xl shadow-sm p-6">
                                <h4 class="font-bold text-lg mb-4">
                                    Obat Terlaris
                                </h4>
                                <div class="space-y-3">
                                    <c:forEach items="${topMedicines}" var="m">
                                        <div class="flex justify-between items-center border-b border-slate-100 pb-3">
                                            <span>${m.medicineName()}</span>

                                            <span class="font-semibold">
                                                ${m.quantitySold()} unit
                                            </span>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>

                            <div class="bg-white rounded-xl shadow-sm p-6">
                                <h4 class="font-bold text-lg mb-4">
                                    Peringatan Stok Rendah
                                </h4>

                                <div class="space-y-3">
                                    <c:forEach items="${lowStock}" var="m">
                                        <div class="flex justify-between items-center border-b border-slate-100 pb-3">
                                            <span>${m.medicineName()}</span>

                                            <span class="text-red-600 font-semibold">
                                                ${m.availableStock()} unit
                                            </span>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>

                        <div class="flex flex-wrap gap-3 mt-8">
                            <a href="${pageContext.request.contextPath}/reports/sales"
                               class="bg-emerald-600 hover:bg-emerald-700 text-white px-5 py-3 rounded-lg">
                                Laporan Penjualan
                            </a>

                            <a href="${pageContext.request.contextPath}/reports/inventory"
                               class="bg-white border border-slate-300 hover:bg-slate-50 px-5 py-3 rounded-lg">
                                Laporan Inventory
                            </a>
                        </div>
                    </c:if>

                    <!-- SALES REPORT -->
                    <c:if test="${pageName eq 'reports/sales'}">
                        <div class="mb-6">
                            <h3 class="text-2xl font-bold">Laporan Penjualan</h3>

                            <p class="text-slate-500 mt-1">
                                Ringkasan penjualan berdasarkan periode.
                            </p>
                        </div>

                        <form method="get" action="${pageContext.request.contextPath}/reports/sales" class="bg-white rounded-xl shadow-sm p-5 mb-6 flex flex-wrap gap-4 items-end">
                            <div>
                                <label class="block text-sm font-medium mb-2">Tanggal Mulai</label>
                                <input type="date" name="startDate" value="<c:out value='${param.startDate}'/>" class="border border-slate-300 rounded-lg px-4 py-3">
                            </div>

                            <div>
                                <label class="block text-sm font-medium mb-2">Tanggal Akhir</label>
                                <input type="date" name="endDate" value="<c:out value='${param.endDate}'/>" class="border border-slate-300 rounded-lg px-4 py-3">
                            </div>

                            <button type="submit" class="bg-emerald-600 hover:bg-emerald-700 text-white px-6 py-3 rounded-lg">
                                Tampilkan
                            </button>
                        </form>

                        <div class="grid grid-cols-1 sm:grid-cols-2 gap-5 mb-6">
                            <div class="bg-white rounded-xl shadow-sm p-6">
                                <p class="text-sm text-slate-500">Total Penjualan</p>
                                <h4 class="text-2xl font-bold mt-2">Rp <fmt:formatNumber value="${report.data.summary.totalSales()}" maxFractionDigits="0"/></h4>
                            </div>
                            <div class="bg-white rounded-xl shadow-sm p-6">
                                <p class="text-sm text-slate-500">Jumlah Transaksi</p>
                                <h4 class="text-2xl font-bold mt-2">${report.data.summary.transactionCount()}</h4>
                            </div>
                        </div>
                        <div class="bg-white rounded-xl shadow-sm p-6 mb-6">
                            <h4 class="font-semibold mb-4">Penjualan per Hari</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50"><tr><th class="p-3">Tanggal</th><th class="p-3">Total</th></tr></thead>
                                    <tbody>
                                        <c:forEach items="${report.data.trend}" var="t">
                                            <tr class="border-t border-slate-100"><td class="p-3">${t.date()}</td><td class="p-3">Rp <fmt:formatNumber value="${t.totalSales()}" maxFractionDigits="0"/></td></tr>
                                                </c:forEach>
                                                <c:if test="${empty report.data.trend}">
                                            <tr><td class="p-3 text-slate-500" colspan="2">Tidak ada penjualan pada periode ini.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <div class="bg-white rounded-xl shadow-sm p-6 mb-6">
                            <h4 class="font-semibold mb-4">Obat Terlaris</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50"><tr><th class="p-3">Nama Obat</th><th class="p-3">Terjual</th></tr></thead>
                                    <tbody>
                                        <c:forEach items="${report.data.topMedicines}" var="m">
                                            <tr class="border-t border-slate-100"><td class="p-3">${m.medicineName()}</td><td class="p-3">${m.quantitySold()}</td></tr>
                                                </c:forEach>
                                                <c:if test="${empty report.data.topMedicines}">
                                            <tr><td class="p-3 text-slate-500" colspan="2">Tidak ada penjualan pada periode ini.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>

                    <!-- INVENTORY REPORT -->
                    <c:if test="${pageName eq 'reports/inventory'}">
                        <div class="mb-6">
                            <h3 class="text-2xl font-bold">Laporan Inventory</h3>
                            <p class="text-slate-500 mt-1">
                                Ringkasan persediaan dan pergerakan stok.
                            </p>
                        </div>

                        <form method="get" action="${pageContext.request.contextPath}/reports/inventory" class="bg-white rounded-xl shadow-sm p-5 mb-6 flex flex-wrap gap-4 items-end">
                            <div>
                                <label class="block text-sm font-medium mb-2">Tanggal Mulai</label>
                                <input type="date" name="startDate" value="<c:out value='${param.startDate}'/>" class="border border-slate-300 rounded-lg px-4 py-3">
                            </div>

                            <div>
                                <label class="block text-sm font-medium mb-2">Tanggal Akhir</label>
                                <input type="date" name="endDate" value="<c:out value='${param.endDate}'/>" class="border border-slate-300 rounded-lg px-4 py-3">
                            </div>

                            <button type="submit" class="bg-emerald-600 hover:bg-emerald-700 text-white px-6 py-3 rounded-lg">
                                Tampilkan
                            </button>
                        </form>

                        <div class="bg-white rounded-xl shadow-sm p-6 mb-6">
                            <h4 class="font-semibold mb-4">Stok Saat Ini</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50"><tr><th class="p-3">Nama Obat</th><th class="p-3">Total Stok</th><th class="p-3">Bisa Dijual</th></tr></thead>
                                    <tbody>
                                        <c:forEach items="${report.data.currentStock}" var="s">
                                            <tr class="border-t border-slate-100"><td class="p-3">${s.medicineName()}</td><td class="p-3">${s.totalStock()}</td><td class="p-3">${s.sellableStock()}</td></tr>
                                                </c:forEach>
                                                <c:if test="${empty report.data.currentStock}">
                                            <tr><td class="p-3 text-slate-500" colspan="3">Belum ada data obat.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <div class="bg-white rounded-xl shadow-sm p-6 mb-6">
                            <h4 class="font-semibold mb-4">Stok Rendah</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50"><tr><th class="p-3">Nama Obat</th><th class="p-3">Tersedia</th><th class="p-3">Minimum</th></tr></thead>
                                    <tbody>
                                        <c:forEach items="${report.data.lowStock}" var="m">
                                            <tr class="border-t border-slate-100"><td class="p-3">${m.medicineName()}</td><td class="p-3">${m.availableStock()}</td><td class="p-3">${m.minimumStock()}</td></tr>
                                                </c:forEach>
                                                <c:if test="${empty report.data.lowStock}">
                                            <tr><td class="p-3 text-slate-500" colspan="3">Tidak ada stok rendah.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <div class="bg-white rounded-xl shadow-sm p-6 mb-6">
                            <h4 class="font-semibold mb-4">Kedaluwarsa dalam 30 Hari</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50"><tr><th class="p-3">Nama Obat</th><th class="p-3">Batch</th><th class="p-3">Jumlah</th><th class="p-3">Kedaluwarsa</th></tr></thead>
                                    <tbody>
                                        <c:forEach items="${report.data.expiringWithin30Days}" var="b">
                                            <tr class="border-t border-slate-100"><td class="p-3"><c:forEach items="${report.data.currentStock}" var="s"><c:if test="${s.medicineId() == b.idObat}">${s.medicineName()}</c:if></c:forEach></td><td class="p-3">${b.idBatch}</td><td class="p-3">${b.jumlahStok}</td><td class="p-3">${b.tanggalKedaluwarsa}</td></tr>
                                                </c:forEach>
                                                <c:if test="${empty report.data.expiringWithin30Days}">
                                            <tr><td class="p-3 text-slate-500" colspan="4">Tidak ada batch yang mendekati kedaluwarsa.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <div class="bg-white rounded-xl shadow-sm p-6 mb-6">
                            <h4 class="font-semibold mb-4">Sudah Kedaluwarsa</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50"><tr><th class="p-3">Nama Obat</th><th class="p-3">Batch</th><th class="p-3">Jumlah</th><th class="p-3">Kedaluwarsa</th></tr></thead>
                                    <tbody>
                                        <c:forEach items="${report.data.expired}" var="b">
                                            <tr class="border-t border-slate-100"><td class="p-3"><c:forEach items="${report.data.currentStock}" var="s"><c:if test="${s.medicineId() == b.idObat}">${s.medicineName()}</c:if></c:forEach></td><td class="p-3">${b.idBatch}</td><td class="p-3">${b.jumlahStok}</td><td class="p-3">${b.tanggalKedaluwarsa}</td></tr>
                                                </c:forEach>
                                                <c:if test="${empty report.data.expired}">
                                            <tr><td class="p-3 text-slate-500" colspan="4">Tidak ada batch kedaluwarsa.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <div class="bg-white rounded-xl shadow-sm p-6 mb-6">
                            <h4 class="font-semibold mb-4">Pergerakan Stok (sesuai periode)</h4>
                            <div class="overflow-x-auto">
                                <table class="w-full text-sm text-left">
                                    <thead class="bg-slate-50"><tr><th class="p-3">Nama Obat</th><th class="p-3">Masuk</th><th class="p-3">Keluar</th><th class="p-3">Selisih</th></tr></thead>
                                    <tbody>
                                        <c:forEach items="${report.data.movements}" var="g">
                                            <tr class="border-t border-slate-100"><td class="p-3">${g.medicineName()}</td><td class="p-3">${g.incoming()}</td><td class="p-3">${g.outgoing()}</td><td class="p-3">${g.netChange()}</td></tr>
                                                </c:forEach>
                                                <c:if test="${empty report.data.movements}">
                                            <tr><td class="p-3 text-slate-500" colspan="4">Tidak ada pergerakan stok pada periode ini.</td></tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </c:if>
                </main>

                <footer class="px-6 py-5 text-center text-sm text-slate-400">
                    Apotek Management System
                </footer>
            </div>
        </div>
    </body>
</html>
