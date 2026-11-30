import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import '../styles/PaymentPages.css';

export default function PaymentCancelled() {
  const location = useLocation();
  const params = new URLSearchParams(location.search);
  const reference = params.get('ref') || sessionStorage.getItem('uniworks_payment_reference');

  return (
    <div className="payment-page">
      <section className="payment-card">
        <span className="payment-indicator cancelled" />
        <h1>Payment cancelled</h1>
        <p>You left the PayFast checkout before completing the payment. No successful payment has been confirmed.</p>
        {reference && <p className="payment-reference">Reference: <strong>{reference}</strong></p>}
        <p>You can return to your client dashboard and restart the payment when you're ready.</p>
        <div className="payment-actions">
          <Link className="btn-black" to="/client-dashboard">Return to dashboard</Link>
          <Link className="btn-outline-small" to="/">Home</Link>
        </div>
      </section>
    </div>
  );
}
