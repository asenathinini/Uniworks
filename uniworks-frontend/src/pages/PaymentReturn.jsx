import React, { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { getPaymentByReference } from '../services/paymentService';
import '../styles/PaymentPages.css';

const POLL_INTERVAL_MS = 2000;
const MAX_ATTEMPTS = 20;

export default function PaymentReturn() {
  const location = useLocation();
  const params = new URLSearchParams(location.search);
  const queryReference = params.get('ref');
  const savedReference = sessionStorage.getItem('uniworks_payment_reference');
  const reference = queryReference || savedReference;

  const [status, setStatus] = useState('CHECKING');
  const [payment, setPayment] = useState(null);
  const [message, setMessage] = useState('');
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    let active = true;
    let timer;

    if (!reference) {
      setStatus('UNKNOWN');
      setMessage('We could not find a payment reference for this checkout.');
      return () => { active = false; };
    }

    const checkPayment = async (currentAttempt = 0) => {
      try {
        const result = await getPaymentByReference(reference);
        if (!active) return;
        setPayment(result);
        setAttempt(currentAttempt + 1);

        if (result.status === 'PAID') {
          setStatus('PAID');
          sessionStorage.removeItem('uniworks_payment_reference');
          sessionStorage.removeItem('uniworks_payment_purpose');
          return;
        }

        if (result.status === 'FAILED') {
          setStatus('FAILED');
          setMessage('PayFast has not confirmed this payment. You can return to your dashboard and try again.');
          return;
        }

        if (currentAttempt + 1 >= MAX_ATTEMPTS) {
          setStatus('PENDING');
          setMessage('Payment is still awaiting confirmation. Check again shortly from your dashboard.');
          return;
        }

        setStatus('CHECKING');
        timer = window.setTimeout(() => checkPayment(currentAttempt + 1), POLL_INTERVAL_MS);
      } catch (error) {
        if (!active) return;
        setAttempt(currentAttempt + 1);
        if (currentAttempt + 1 >= MAX_ATTEMPTS) {
          setStatus('PENDING');
          setMessage(error.message || 'We could not confirm the payment yet. Please check your dashboard shortly.');
          return;
        }
        timer = window.setTimeout(() => checkPayment(currentAttempt + 1), POLL_INTERVAL_MS);
      }
    };

    checkPayment();
    return () => {
      active = false;
      window.clearTimeout(timer);
    };
  }, [reference]);

  const title = status === 'PAID'
    ? 'Payment confirmed'
    : status === 'FAILED'
      ? 'Payment not completed'
      : status === 'UNKNOWN'
        ? 'Payment reference missing'
        : 'Checking your payment';

  return (
    <div className="payment-page">
      <section className="payment-card">
        <span className={`payment-indicator ${status.toLowerCase()}`} />
        <h1>{title}</h1>
        {status === 'CHECKING' && <p>PayFast may take a moment to notify UniWorks. Please keep this page open while we check.</p>}
        {status === 'PAID' && <p>Your payment was confirmed. Your assignment status will update automatically.</p>}
        {message && <p className="payment-message">{message}</p>}
        {reference && <p className="payment-reference">Reference: <strong>{reference}</strong></p>}
        {payment?.purpose && <p>Payment type: {payment.purpose.replaceAll('_', ' ').toLowerCase()}</p>}
        {status === 'CHECKING' && <p className="payment-small">Check {attempt + 1} of {MAX_ATTEMPTS}</p>}
        <div className="payment-actions">
          <Link className="btn-black" to="/client-dashboard">Client dashboard</Link>
          <Link className="btn-outline-small" to="/student-dashboard">Student dashboard</Link>
        </div>
      </section>
    </div>
  );
}
