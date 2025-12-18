import { useGetLatestUsersQuery, useGetUsersCountQuery } from '../app/userApi';
import { useGetProductsCountQuery, useGetPendingProductsCountQuery } from '../app/productApi';
import { useGetCategoriesCountQuery } from '../app/categoryApi';

const Dashboard: React.FC = () => {
  const { data: countData, isLoading: isCountLoading } = useGetUsersCountQuery();
  const { data: latestUsersData, isLoading: isLatestUsersLoading } = useGetLatestUsersQuery();
  const { data: productCountData, isLoading: isProductCountLoading } = useGetProductsCountQuery();
  const { data: pendingProductCountData, isLoading: isPendingProductCountLoading } = useGetPendingProductsCountQuery();
  const { data: categoryCountData, isLoading: isCategoryCountLoading } = useGetCategoriesCountQuery();

  const stats = [
    {
      id: 'total-products',
      title: 'Toplam Ürün',
      value: isProductCountLoading ? '...' : (productCountData ?? 0).toLocaleString(),
      icon: (
        <svg className="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
        </svg>
      ),
      bgColor: 'bg-primary/10',
      iconColor: 'text-primary',
    },
    {
      id: 'pending-products',
      title: 'İnceleme Bekleyen',
      value: isPendingProductCountLoading ? '...' : (pendingProductCountData ?? 0).toLocaleString(),
      icon: (
        <svg className="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      ),
      bgColor: 'bg-accent/10',
      iconColor: 'text-accent',
    },
    {
      id: 'categories',
      title: 'Kategori Sayısı',
      value: isCategoryCountLoading ? '...' : (categoryCountData ?? 0).toLocaleString(),
      icon: (
        <svg className="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" />
        </svg>
      ),
      bgColor: 'bg-secondary/20',
      iconColor: 'text-secondary',
    },
    {
      id: 'total-users',
      title: 'Toplam Kullanıcı',
      value: isCountLoading ? '...' : (countData?.data || 0).toLocaleString(),
      icon: (
        <svg className="w-8 h-8" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
        </svg>
      ),
      bgColor: 'bg-primary/10',
      iconColor: 'text-primary',
    },
  ];

  const recentUsers = latestUsersData?.data || [];

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-semibold text-text">Dashboard</h1>
        <p className="text-text/60 mt-1">Hoş geldiniz! İşte sisteminizin genel görünümü.</p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {stats.map((stat) => (
          <div
            key={stat.id}
            className="bg-white rounded-lg shadow-sm border border-primary/10 p-6 hover:shadow-md transition-shadow duration-200"
          >
            <div className="flex items-center justify-between">
              <div className="flex-1">
                <p className="text-sm font-medium text-text/60 mb-1">{stat.title}</p>
                <p className="text-3xl font-semibold text-text">{stat.value}</p>
              </div>
              <div className={`${stat.bgColor} ${stat.iconColor} p-3 rounded-lg`}>
                {stat.icon}
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Recent Users Table */}
      <div className="bg-white rounded-lg shadow-sm border border-primary/10 overflow-hidden">
        <div className="px-6 py-4 border-b border-primary/10">
          <h2 className="text-xl font-semibold text-text">Son Kayıt Olan Üyeler</h2>
          <p className="text-sm text-text/60 mt-1">Sisteme en son katılan kullanıcılar</p>
        </div>
        
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-neutral/50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Kullanıcı
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Email
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Kayıt Tarihi
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-text/70 uppercase tracking-wider">
                  Durum
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-primary/10">
              {isLatestUsersLoading ? (
                <tr>
                  <td colSpan={4} className="px-6 py-8 text-center text-text/40">Yükleniyor...</td>
                </tr>
              ) : recentUsers.length > 0 ? (
                recentUsers.map((user) => {
                  const fullName = `${user.firstName} ${user.lastName}`;
                  return (
                    <tr key={user.id} className="hover:bg-neutral/30 transition-colors">
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="flex items-center">
                          <div className="w-10 h-10 rounded-full bg-primary/20 flex items-center justify-center text-primary font-semibold">
                            {fullName.trim().charAt(0) || user.userName.charAt(0)}
                          </div>
                          <div className="ml-4">
                            <div className="text-sm font-medium text-text">{fullName.trim() || user.userName}</div>
                          </div>
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="text-sm text-text/70">{user.email}</div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="text-sm text-text/70">
                          {user.createdDate 
                            ? new Date(user.createdDate).toLocaleDateString('tr-TR') 
                            : (user as any).CreatedDate 
                              ? new Date((user as any).CreatedDate).toLocaleDateString('tr-TR')
                              : '-'}
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className={`px-3 py-1 inline-flex text-xs leading-5 font-semibold rounded-full bg-primary/20 text-primary`}>
                          Aktif
                        </span>
                      </td>
                    </tr>
                  );
                })
              ) : (
                <tr>
                  <td colSpan={4} className="px-6 py-8 text-center text-text/40">Henüz kullanıcı bulunmuyor.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        
        <div className="px-6 py-4 border-t border-primary/10 bg-neutral/30">
          <a
            href="/users"
            className="text-sm font-medium text-primary hover:text-primary/80 transition-colors"
          >
            Tüm kullanıcıları görüntüle →
          </a>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
