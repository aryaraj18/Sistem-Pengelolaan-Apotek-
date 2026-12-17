package com.apotek.management;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.account.controller.AccountController;
import com.account.entity.User;
import com.account.repository.UserRepository;
import com.account.service.UserService;

import com.catalog.controller.CatalogController;
import com.catalog.entity.Medicine;
import com.catalog.repository.MedicineRepository;
import com.catalog.service.CatalogService;

import com.config.SecurityConfig;

import com.inventory.controller.InventoryController;
import com.inventory.repository.StockBatchRepository;
import com.inventory.repository.StockMovementRepository;
import com.inventory.service.InventoryService;

import com.pos.controller.POSController;
import com.pos.controller.SaleHistoryController;
import com.pos.dto.CheckoutForm;
import com.pos.dto.CheckoutItemForm;
import com.pos.entity.Sale;
import com.pos.service.POSService;
import com.pos.service.ReceiptService;
import com.pos.service.SaleHistoryService;
import com.pos.repository.SaleRepository;

import com.report.controller.ReportController;
import com.report.dto.DashboardSummary;
import com.report.dto.ReportFilter;
import com.report.dto.ReportResult;
import com.report.generator.InventoryReportGenerator;
import com.report.generator.SalesReportGenerator;
import com.report.service.DashboardService;

@WebServlet(urlPatterns = {
        "/",
        "/login",
        "/register",
        "/logout",
        "/admin/*",
        "/catalog/*",
        "/inventory/*",
        "/pos/*",
        "/sales/*",
        "/reports/*"
})

public class ApotekManagementApplication extends HttpServlet {
    private static final String URL = "jdbc:mysql://localhost:3306/apotek_db?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private AccountController accountController;
    private CatalogController catalogController;
    private InventoryController inventoryController;
    private POSService posService;
    private SaleHistoryController saleHistoryController;
    private ReportController reportController;
    private SecurityConfig securityConfig;

    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("   APOTEK MANAGEMENT SYSTEM");
        System.out.println("================================");

        try (Connection connection = getConnection()) {
            System.out.println("Koneksi database berhasil!");
            System.out.println("Database: apotek_db");
        } catch (SQLException e) {
            System.out.println("Koneksi database gagal!");
            System.out.println(e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    @Override
    public void init() throws ServletException {
        // akun
        UserRepository userRepository = new UserRepository.JdbcUserRepository();
        UserService userService = new UserService(userRepository, SecurityConfig.passwordEncoder());
        accountController = new AccountController(userService);
        securityConfig = new SecurityConfig(userService);

        // katalog
        MedicineRepository medicineRepository = new MedicineRepository.JdbcMedicineRepository();
        CatalogService catalogService = new CatalogService(medicineRepository);
        catalogController = new CatalogController(catalogService);

        // penyimpanan
        StockBatchRepository batchRepository = new StockBatchRepository.JdbcStockBatchRepository();
        StockMovementRepository movementRepository = new StockMovementRepository.JdbcStockMovementRepository();
        InventoryService inventoryService = new InventoryService(batchRepository, movementRepository);
        inventoryController = new InventoryController(inventoryService, catalogService);

        // POS
        SaleRepository saleRepository = new SaleRepository.JdbcSaleRepository();
        posService = new POSService(saleRepository, catalogService, inventoryService);

        // history
        SaleHistoryService historyService = new SaleHistoryService(saleRepository);
        ReceiptService receiptService = new ReceiptService();
        saleHistoryController = new SaleHistoryController(historyService, receiptService);

        // laporan
        SalesReportGenerator salesGenerator = new SalesReportGenerator(saleRepository);
        InventoryReportGenerator inventoryGenerator = new InventoryReportGenerator(batchRepository, movementRepository,
                catalogService);
        DashboardService dashboardService = new DashboardService(salesGenerator, inventoryGenerator);
        reportController = new ReportController(dashboardService, salesGenerator, inventoryGenerator);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = getRequestPath(request);
        try {
            // halaman awal
            if (path.equals("/") || path.equals("/login")) {
                if (path.equals("/")) {
                    if (getLoggedInUser(request) == null) {
                        redirect(request, response, "/login");
                    } else {
                        redirect(request, response, "/reports");
                    }
                    return;
                }

                renderView(request, response, accountController.loginPage(), new HashMap<>());
                return;
            }

            if (path.equals("/register")) {
                Map<String, Object> model = new HashMap<>();
                String view = accountController.registerForm(model);
                renderView(request, response, view, model);
                return;
            }

            if (path.equals("/logout")) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }

                redirect(request, response, "/login");
                return;
            }

            // validasi google and role
            User currentUser = getLoggedInUser(request);
            if (!securityConfig.canAccess(path, currentUser)) {
                if (currentUser == null) {
                    redirect(request, response, "/login");
                } else {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                }

                return;
            }

            Map<String, Object> model = new HashMap<>();
            String view = null;

            // akun
            if (path.equals("/admin/staff")) {
                view = accountController.staffList(model);

            } else if (path.equals("/admin/staff/new")) {
                view = accountController.staffForm(model);

                // katalog
            } else if (path.equals("/catalog")) {
                String query = request.getParameter("query");
                view = catalogController.list(query, model);

            } else if (path.equals("/catalog/new")) {
                view = catalogController.createForm(model);

            } else if (path.startsWith("/catalog/")) {
                String idPath = path.substring("/catalog/".length());
                if (idPath.endsWith("/edit")) {
                    Long id = Long.valueOf(idPath.replace("/edit", ""));
                    view = catalogController.editForm(id, model);

                } else {
                    Long id = Long.valueOf(idPath);
                    view = catalogController.detail(id, model);
                }

                // penyimpanan
            } else if (path.equals("/inventory")) {
                view = inventoryController.showStockOverlay(model);

            } else if (path.equals("/inventory/receive")) {
                view = inventoryController.showReceiveForm(model);

            } else if (path.equals("/inventory/batches")) {
                Long id = Long.valueOf(request.getParameter("id"));
                view = inventoryController.showBatches(id, model);

            } else if (path.equals("/inventory/history")) {
                Long id = Long.valueOf(request.getParameter("id"));
                view = inventoryController.showHistory(id, model);

                // POS
            } else if (path.equals("/pos")) {
                POSController controller = new POSController(posService, currentUser.getId());
                model.put("medicines", controller.searchMedicine(""));
                view = controller.showPOS();

            } else if (path.equals("/pos/checkout-result")) {
                Long saleId = Long.valueOf(request.getParameter("saleId"));
                POSController controller = new POSController(posService, currentUser.getId());
                view = controller.showCheckoutResult(saleId);
                model.put("sale", saleHistoryController.showSaleDetail(saleId));

                // history penjualan
            } else if (path.equals("/sales") || path.equals("/sales/history")) {
                LocalDate endDate = LocalDate.now();
                LocalDate startDate = endDate.minusDays(6);
                if (request.getParameter("startDate") != null && !request.getParameter("startDate").isBlank()) {
                    startDate = LocalDate.parse(request.getParameter("startDate"));
                }

                if (request.getParameter("endDate") != null && !request.getParameter("endDate").isBlank()) {
                    endDate = LocalDate.parse(request.getParameter("endDate"));
                }

                List<Sale> sales = saleHistoryController.dispSales(startDate.atStartOfDay(),
                        endDate.atTime(LocalTime.MAX));

                model.put("sales", sales);
                model.put("startDate", startDate);
                model.put("endDate", endDate);

                view = "sales/history";

            } else if (path.equals("/sales/detail")) {
                Long id = Long.valueOf(request.getParameter("id"));
                model.put("sale", saleHistoryController.showSaleDetail(id));
                view = "sales/detail";

            } else if (path.equals("/sales/receipt")) {
                Long id = Long.valueOf(request.getParameter("id"));
                model.put("receipt", saleHistoryController.showReceipt(id));
                view = "sales/receipt";

                // laporan
            } else if (path.equals("/reports")) {
                model.putAll(reportController.showDashboard());
                DashboardSummary summary = (DashboardSummary) model.get("summary");

                model.put("totalSales", summary.sales().totalSales());
                model.put("lowStockCount", summary.lowStockCount());
                model.put("expiringBatchCount", summary.expiringBatchCount());
                view = "reports/dashboard";

            } else if (path.equals("/reports/sales")) {
                ReportResult result = reportController.showSalesReport(getReportFilter(request));
                model.put("report", result);
                view = "reports/sales";

            } else if (path.equals("/reports/inventory")) {
                ReportResult result = reportController.showInventoryReport(getReportFilter(request));
                model.put("report", result);
                view = "reports/inventory";
            }

            if (view == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            renderView(request, response, view, model);

        } catch (Exception e) {
            showError(request, response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = getRequestPath(request);
        try {
            // login
            if (path.equals("/login")) {
                User user = securityConfig.authenticate(request.getParameter("username"),
                        request.getParameter("password"));
                request.getSession(true).setAttribute("loggedInUser", user);
                redirect(request, response, "/reports");
                return;
            }

            // regist
            if (path.equals("/register")) {
                Map<String, Object> model = new HashMap<>();
                User user = getUserFromRequest(request);
                String view = accountController.register(user, model);
                renderView(request, response, view, model);
                return;
            }

            // validasi login
            User currentUser = getLoggedInUser(request);
            if (!securityConfig.canAccess(path, currentUser)) {
                if (currentUser == null) {
                    redirect(request, response, "/login");
                } else {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                }
                return;
            }

            String view = null;

            // bikin staff
            if (path.equals("/admin/staff")) {
                Map<String, Object> model = new HashMap<>();
                User user = getUserFromRequest(request);
                user.setRole(request.getParameter("role"));
                view = accountController.createStaff(user, model);
                renderView(request, response, view, model);
                return;

                // toggle staff
            } else if (path.startsWith("/admin/staff/")) {
                String idPath = path.substring("/admin/staff/".length());
                if (idPath.endsWith("/toggle")) {
                    Long id = Long.valueOf(idPath.replace("/toggle", ""));
                    view = accountController.toggleActive(id);
                }

                // nambah jenis obat
            } else if (path.equals("/catalog")) {
                Medicine medicine = getMedicineFromRequest(request);
                view = catalogController.create(medicine);

                // update atau hapus obat
            } else if (path.startsWith("/catalog/")) {
                String idPath = path.substring("/catalog/".length());
                                if (idPath.endsWith("/remove")) {
                    if (!currentUser.hasRole("ADMIN")) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN);
                        return;
                    }
                    view = catalogController.remove(Long.valueOf(idPath.replace("/remove", "")));
                } else if (idPath.endsWith("/activate")) {
                    view = catalogController.activate(Long.valueOf(idPath.replace("/activate", "")));
                } else if (idPath.endsWith("/delete")) {
                    Long id = Long.valueOf(idPath.replace("/delete", ""));
                    view = catalogController.delete(id);
                } else {
                    Long id = Long.valueOf(idPath);
                    Medicine medicine = getMedicineFromRequest(request);
                    view = catalogController.update(id, medicine);
                }

                // penerimaan stok
            } else if (path.equals("/inventory/receive")) {
                Long idObat = Long.valueOf(request.getParameter("idObat"));
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                String expiryValue = request.getParameter("expiry");
                LocalDate expiry = null;
                if (expiryValue != null && !expiryValue.isBlank()) {
                    expiry = LocalDate.parse(expiryValue);
                }

                view = inventoryController.receiveStock(idObat, quantity, expiry);

                // checkout
            } else if (path.equals("/pos/checkout")) {
                CheckoutForm form = getCheckoutForm(request);
                POSController controller = new POSController(posService, currentUser.getId());
                view = controller.checkout(form);

            }

            if (view == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            renderView(request, response, view, new HashMap<>());

        } catch (Exception e) {
            showError(request, response, e);
        }
    }

    private String getRequestPath(HttpServletRequest request) {
        String path = request.getServletPath();
        if (request.getPathInfo() != null) {
            path += request.getPathInfo();
        }

        if (path == null || path.isEmpty()) {
            return "/";
        }
        return path;
    }

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        Object user = session.getAttribute("loggedInUser");
        if (user instanceof User) {
            return (User) user;
        }
        return null;
    }

    private User getUserFromRequest(HttpServletRequest request) {
        User user = new User();
        user.setUsername(request.getParameter("username"));
        user.setPasswordHash(request.getParameter("password"));
        user.setName(request.getParameter("name"));
        user.setPhone(request.getParameter("phone"));
        return user;
    }

    private Medicine getMedicineFromRequest(HttpServletRequest request) {
        Medicine medicine = new Medicine();
        medicine.setCode(request.getParameter("code"));
        medicine.setName(request.getParameter("name"));
        medicine.setCategory(request.getParameter("category"));
        medicine.setUnit(request.getParameter("unit"));
        medicine.setSellPrice(new BigDecimal(request.getParameter("sellPrice")));
        medicine.setMinimumStock(Integer.parseInt(request.getParameter("minimumStock")));
        medicine.setDescription(request.getParameter("description"));
        return medicine;
    }

    private CheckoutForm getCheckoutForm(HttpServletRequest request) {
        CheckoutForm form = new CheckoutForm();
        List<CheckoutItemForm> items = new ArrayList<>();
        String[] medicineIds = request.getParameterValues("medicineId");
        String[] quantities = request.getParameterValues("quantity");
        if (medicineIds != null && quantities != null) {
            for (int i = 0; i < medicineIds.length; i++) {
                if (medicineIds[i] == null || medicineIds[i].isBlank()) {
                    continue;
                }

                Long medicineId = Long.valueOf(medicineIds[i]);
                int quantity = Integer.parseInt(quantities[i]);
                items.add(new CheckoutItemForm(medicineId, quantity));
            }
        }

        form.setItems(items);
        String paymentMethod = request.getParameter("paymentMethod");
        form.setPaymentMethod(paymentMethod);
        if ("CASH".equalsIgnoreCase(paymentMethod)) {
            String cash = request.getParameter("cashReceived");
            if (cash != null && !cash.isBlank()) {
                form.setCashReceived(new BigDecimal(cash));
            }
            form.setPaymentReference(null);

        } else {
            form.setCashReceived(null);
            String reference = request.getParameter("paymentReference");
            if (reference != null && !reference.isBlank()) {
                form.setPaymentReference(reference);
            }
        }
        return form;
    }

    private ReportFilter getReportFilter(HttpServletRequest request) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);
        String start = request.getParameter("startDate");
        String end = request.getParameter("endDate");
        if (start != null && !start.isBlank()) {
            startDate = LocalDate.parse(start);
        }

        if (end != null && !end.isBlank()) {
            endDate = LocalDate.parse(end);
        }
        return new ReportFilter(startDate, endDate);
    }

    private void renderView(HttpServletRequest request, HttpServletResponse response, String view,
            Map<String, Object> model) throws ServletException, IOException {
        if (view.startsWith("redirect:")) {
            String destination = view.substring("redirect:".length());
            response.sendRedirect(request.getContextPath() + destination);
            return;
        }

        for (Map.Entry<String, Object> entry : model.entrySet()) {
            request.setAttribute(entry.getKey(), entry.getValue());
        }

        request.setAttribute("pageName", view);
        String jsp;
        if (view.equals("login")) {
            jsp = "/WEB-INF/views/login.jsp";
        } else {
            jsp = "/WEB-INF/views/page.jsp";
        }

        request.getRequestDispatcher(jsp).forward(request, response);
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, Exception e)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        request.setAttribute("error", e.getMessage());
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }

}