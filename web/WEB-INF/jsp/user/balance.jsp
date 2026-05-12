<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/includes/header.jsp" %>
<%@ include file="/WEB-INF/jsp/common/alert.jsp" %>

<main>
    <h2 class="mb-4">Current Balance</h2>
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card shadow text-center">
                <div class="card-body">
                    <h3 class="card-title">Your Balance</h3>
                    <p class="display-4">
                        <%
                            Double bal = (Double) request.getAttribute("balance");
                            if (bal == null) bal = 0.0;
                        %>$<%= String.format("%,.2f", bal) %>
                    </p>
                </div>
            </div>
        </div>
    </div>
    <div class="text-center mt-3">
        <a href="${pageContext.request.contextPath}/user/panel" class="btn btn-primary">Back to Dashboard</a>
    </div>
</main>

</div> <!-- Close container -->
</body>
</html>