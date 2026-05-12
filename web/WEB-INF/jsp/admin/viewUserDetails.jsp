<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<main>
    <h2 class="mb-4">All Users</h2>
    <div class="card shadow">
        <div class="card-body">
            <c:if test="${not empty users}">
                <div class="table-responsive">
                    <table class="table table-striped table-hover">
                        <thead class="table-dark">
                            <tr>
                                <th>Account #</th>
                                <th>Name</th>
                                <th>Phone</th>
                                <th>Balance</th>
                                <th>Role</th>
                                <th>Created</th>
                            </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td>${u.accountNumber}</td>
                                <td>${u.userName}</td>
                                <td>${u.phoneNumber}</td>
                                <td>$<fmt:formatNumber value="${u.balance}" type="number" minFractionDigits="2"/></td>
                                <td>${u.role}</td>
                                <td>${u.createdAt}</td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:if>
            <c:if test="${empty users}">
                <p class="text-muted">No users found.</p>
            </c:if>
        </div>
    </div>
</main>

</div> <!-- Close container -->
</body>
</html>
