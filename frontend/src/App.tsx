import { createBrowserRouter, Navigate, RouterProvider } from 'react-router';
import { AppLayout } from './components/AppLayout';
import { AuthProvider } from './context/AuthProvider';
import { AvailableOfferingsPage } from './pages/AvailableOfferingsPage';
import { CoursesPage } from './pages/CoursesPage';
import { HomePage } from './pages/HomePage';
import { LoginPage } from './pages/LoginPage';
import { MyRegistrationPage } from './pages/MyRegistrationPage';
import { ProfessorsPage } from './pages/ProfessorsPage';
import { ProfilePage } from './pages/ProfilePage';
import { SemesterPage } from './pages/SemesterPage';
import { SemestersPage } from './pages/SemestersPage';
import { StudentsPage } from './pages/StudentsPage';
import { SubjectsPage } from './pages/SubjectsPage';
import { PublicOnly, RequireAuth, RequireRole } from './routes/guards';

const router = createBrowserRouter([
    {
        element: <PublicOnly />,
        children: [{ path: '/login', element: <LoginPage /> }],
    },
    {
        element: <RequireAuth />,
        children: [
            {
                element: <AppLayout />,
                children: [
                    { path: '/', element: <HomePage /> },
                    { path: '/perfil', element: <ProfilePage /> },
                    {
                        element: <RequireRole roles={['SECRETARY']} />,
                        children: [
                            { path: '/cursos', element: <CoursesPage /> },
                            {
                                path: '/disciplinas',
                                element: <SubjectsPage />,
                            },
                            {
                                path: '/professores',
                                element: <ProfessorsPage />,
                            },
                            { path: '/alunos', element: <StudentsPage /> },
                            {
                                path: '/semestres',
                                element: <SemestersPage />,
                            },
                            {
                                path: '/semestres/:id',
                                element: <SemesterPage />,
                            },
                        ],
                    },
                    {
                        element: <RequireRole roles={['STUDENT']} />,
                        children: [
                            {
                                path: '/ofertas',
                                element: <AvailableOfferingsPage />,
                            },
                            {
                                path: '/minha-matricula',
                                element: <MyRegistrationPage />,
                            },
                        ],
                    },
                ],
            },
        ],
    },
    { path: '*', element: <Navigate to="/" replace /> },
]);

export default function App() {
    return (
        <AuthProvider>
            <RouterProvider router={router} />
        </AuthProvider>
    );
}
