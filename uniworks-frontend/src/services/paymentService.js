import api from './api';

export const getMyPayments = () => api('/payment/mine');

export const getPaymentByReference = (reference) =>
  api(`/payment/${encodeURIComponent(reference)}`);

export const createPaymentCheckout = ({ assignmentId, purpose }) =>
  api('/payment/checkout', {
    method: 'POST',
    body: { assignmentId: Number(assignmentId), purpose },
  });

export const redirectToPayFast = async ({ assignmentId, purpose }) => {
  const checkout = await createPaymentCheckout({ assignmentId, purpose });

  if (!checkout?.reference || !checkout?.actionUrl || !checkout?.fields) {
    throw new Error('The backend returned incomplete PayFast checkout details.');
  }

  sessionStorage.setItem('uniworks_payment_reference', checkout.reference);
  sessionStorage.setItem('uniworks_payment_purpose', purpose);

  const form = document.createElement('form');
  form.method = 'POST';
  form.action = checkout.actionUrl;
  form.style.display = 'none';

  Object.entries(checkout.fields).forEach(([name, value]) => {
    if (value === undefined || value === null) return;
    const input = document.createElement('input');
    input.type = 'hidden';
    input.name = name;
    input.value = String(value);
    form.appendChild(input);
  });

  document.body.appendChild(form);
  form.submit();
};
