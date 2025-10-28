using IS.ProductService.Application.IRepositories.NoSQL;
using IS.ProductService.Persistence.Context;
using MongoDB.Driver;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace IS.ProductService.Persistence.Repositories.NoSQL
{
    public class MongoUnitOfWork : IMongoUnitOfWork
    {
        private readonly MongoDbContext _context;
        public IClientSessionHandle Session { get; private set; }

        // DbContext'inizi enjekte edin (Singleton olmalı)
        public MongoUnitOfWork(MongoDbContext context)
        {
            _context = context;
        }

        public async Task BeginTransactionAsync(CancellationToken cancellationToken = default)
        {
            Session = await _context.Client.StartSessionAsync(cancellationToken: cancellationToken);
            Session.StartTransaction();
        }

        public async Task CommitTransactionAsync(CancellationToken cancellationToken = default)
        {
            if (Session == null)
                throw new InvalidOperationException("Transaction not started.");

            await Session.CommitTransactionAsync(cancellationToken);
        }

        public async Task AbortTransactionAsync(CancellationToken cancellationToken = default)
        {
            if (Session == null)
                throw new InvalidOperationException("Transaction not started.");

            await Session.AbortTransactionAsync(cancellationToken);
        }

        public async ValueTask DisposeAsync()
        {
            Session?.Dispose();
        }
    }
}
