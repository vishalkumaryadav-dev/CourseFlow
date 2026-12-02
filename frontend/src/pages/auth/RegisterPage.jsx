import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { GraduationCap, User, Mail, Lock, ArrowRight, AlertCircle, ShieldCheck, KeyRound } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';

const EMAIL_REGEX = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

export default function RegisterPage() {
  const { user, sendRegistrationOtp, verifyRegistrationOtp } = useAuth();
  const navigate = useNavigate();

  const [step, setStep] = useState('DETAILS'); // 'DETAILS' | 'OTP'
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [otp, setOtp] = useState('');
  const [info, setInfo] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (user) {
      navigate(
        user.role === 'ADMIN'
          ? '/admin/dashboard'
          : user.role === 'INSTRUCTOR'
          ? '/instructor/dashboard'
          : '/learner/my-learning',
        { replace: true }
      );
    }
  }, [user, navigate]);

  const handleSendOtp = async (e) => {
    e.preventDefault();
    setError('');
    setInfo('');

    const trimmedEmail = email.trim();
    if (!EMAIL_REGEX.test(trimmedEmail)) {
      setError('Please enter a valid email address (e.g. name@domain.com).');
      return;
    }
    if (password.length < 8) {
      setError('Password must be at least 8 characters.');
      return;
    }

    setSubmitting(true);
    try {
      await sendRegistrationOtp(name, trimmedEmail, password);
      setStep('OTP');
      setInfo(`We sent a 6-digit verification code to ${trimmedEmail}.`);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to send verification code. Please check your details.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setError('');
    setInfo('');
    if (!/^\d{6}$/.test(otp.trim())) {
      setError('Please enter the 6-digit verification code.');
      return;
    }
    setSubmitting(true);
    try {
      await verifyRegistrationOtp(email.trim(), otp.trim());
      navigate('/learner/my-learning', { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid or expired verification code.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#edf0f5] p-4 flex flex-col justify-between">
      <header className="glass !rounded-[18px] max-w-[1400px] w-full mx-auto px-5 py-3 flex items-center justify-between">
        <Link to="/login" className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-[14px] bg-[#245bd6] flex items-center justify-center text-white shadow-[0_6px_15px_#245bd633]">
            <GraduationCap className="w-5 h-5" />
          </div>
          <div className="leading-tight">
            <span className="text-[20px] font-extrabold text-[#182230] tracking-[-0.06em]">courseflow.</span>
            <div className="text-[11px] text-[#64748b]">Learning platform</div>
          </div>
        </Link>
        <Link to="/login" className="forma-btn !py-2 !px-3.5 text-xs">
          Sign In
        </Link>
      </header>

      <main className="flex-1 flex items-center justify-center px-2 py-10">
        <div className="w-full max-w-[440px]">
          <div className="text-center mb-6">
            <div className="text-[11px] font-bold tracking-[1.8px] text-[#245bd6] uppercase mb-2">
              LEARNER ONBOARDING
            </div>
            <h1 className="text-3xl font-extrabold text-[#182230] tracking-[-0.04em]">
              {step === 'DETAILS' ? 'Create Learner Account' : 'Verify Your Email'}
            </h1>
            <p className="text-sm text-[#64748b] mt-1.5">
              {step === 'DETAILS'
                ? 'Enroll in courses and track your learning progress'
                : 'Enter the 6-digit code sent to your email address'}
            </p>
          </div>

          <div className="glass p-6 sm:p-8">
            {error && (
              <div className="mb-4 p-3 rounded-[13px] bg-rose-50 border border-rose-200 flex items-start gap-2.5 text-sm text-rose-700">
                <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
                <span>{error}</span>
              </div>
            )}
            {info && (
              <div className="mb-4 p-3 rounded-[13px] bg-[#dcf5e6] border border-[#9bd7b0] flex items-start gap-2.5 text-sm text-[#116b37]">
                <ShieldCheck className="w-4 h-4 shrink-0 mt-0.5" />
                <span>{info}</span>
              </div>
            )}

            {step === 'DETAILS' ? (
              <form onSubmit={handleSendOtp} className="flex flex-col gap-4">
                <div>
                  <label className="block text-xs font-semibold text-[#182230] mb-1.5" htmlFor="name">
                    Full Name
                  </label>
                  <div className="relative">
                    <User className="w-4 h-4 text-[#64748b] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                    <input
                      id="name"
                      type="text"
                      required
                      value={name}
                      onChange={(e) => setName(e.target.value)}
                      placeholder="Alice Johnson"
                      className="w-full h-11 pl-10 pr-3.5 rounded-[13px] bg-[#f7f9fc] border border-[#cbd5e1] text-sm text-[#182230] placeholder:text-[#64748b] focus:bg-white focus:border-[#245bd6] focus:outline-none"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-[#182230] mb-1.5" htmlFor="reg-email">
                    Work Email
                  </label>
                  <div className="relative">
                    <Mail className="w-4 h-4 text-[#64748b] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                    <input
                      id="reg-email"
                      type="email"
                      required
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      placeholder="alice@company.com"
                      className="w-full h-11 pl-10 pr-3.5 rounded-[13px] bg-[#f7f9fc] border border-[#cbd5e1] text-sm text-[#182230] placeholder:text-[#64748b] focus:bg-white focus:border-[#245bd6] focus:outline-none"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-[#182230] mb-1.5" htmlFor="reg-password">
                    Password (min. 8 characters)
                  </label>
                  <div className="relative">
                    <Lock className="w-4 h-4 text-[#64748b] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                    <input
                      id="reg-password"
                      type="password"
                      required
                      minLength={8}
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      placeholder="••••••••••••"
                      className="w-full h-11 pl-10 pr-3.5 rounded-[13px] bg-[#f7f9fc] border border-[#cbd5e1] text-sm text-[#182230] placeholder:text-[#64748b] focus:bg-white focus:border-[#245bd6] focus:outline-none"
                    />
                  </div>
                </div>

                <button type="submit" disabled={submitting} className="forma-btn-primary w-full mt-2">
                  <span>{submitting ? 'Sending code...' : 'Send Verification Code'}</span>
                  <ArrowRight className="w-4 h-4" />
                </button>
              </form>
            ) : (
              <form onSubmit={handleVerifyOtp} className="flex flex-col gap-4">
                <div>
                  <label className="block text-xs font-semibold text-[#182230] mb-1.5" htmlFor="reg-otp">
                    6-Digit Verification Code
                  </label>
                  <div className="relative">
                    <KeyRound className="w-4 h-4 text-[#64748b] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                    <input
                      id="reg-otp"
                      type="text"
                      inputMode="numeric"
                      maxLength={6}
                      required
                      value={otp}
                      onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
                      placeholder="123456"
                      className="w-full h-11 pl-10 pr-3.5 rounded-[13px] bg-[#f7f9fc] border border-[#cbd5e1] text-sm tracking-[0.25em] font-semibold text-[#182230] placeholder:text-[#64748b] focus:bg-white focus:border-[#245bd6] focus:outline-none"
                    />
                  </div>
                </div>

                <button type="submit" disabled={submitting} className="forma-btn-primary w-full mt-1">
                  <span>{submitting ? 'Verifying...' : 'Verify & Create Account'}</span>
                  <ArrowRight className="w-4 h-4" />
                </button>

                <div className="flex items-center justify-between text-xs pt-1">
                  <button
                    type="button"
                    disabled={submitting}
                    onClick={() => {
                      setStep('DETAILS');
                      setOtp('');
                      setError('');
                      setInfo('');
                    }}
                    className="text-[#64748b] hover:text-[#182230] font-medium"
                  >
                    &larr; Change Email
                  </button>
                  <button
                    type="button"
                    disabled={submitting}
                    onClick={handleSendOtp}
                    className="text-[#245bd6] hover:underline font-semibold"
                  >
                    Resend Code
                  </button>
                </div>
              </form>
            )}

            <div className="mt-6 pt-5 border-t border-[#dce2ea] text-center">
              <p className="text-xs text-[#64748b]">
                Already have an account?{' '}
                <Link to="/login" className="font-semibold text-[#245bd6] hover:underline">
                  Sign in
                </Link>
              </p>
            </div>
          </div>
        </div>
      </main>

      <footer className="py-3 text-center text-xs text-[#64748b]">
        CourseFlow Learning Operations Platform
      </footer>
    </div>
  );
}
