//
//  SearchItemView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-11-10.
//

import SwiftUI
import Shared

struct SearchItemView: View {
    let stock: StockSearchResult
    
    var body: some View {
        HStack {
            Circle()
                .fill(Color.gray.opacity(0.2))
                .overlay(
                    Text(String(stock.ticker.prefix(1)))
                        .font(.headline)
                        .foregroundStyle(.gray)
                )
                .frame(width: 40, height: 40)
            
            VStack(alignment: .leading) {
                Text(stock.ticker)
                    .fontWeight(.bold)
                if let name = stock.name {
                    Text(name)
                        .font(.caption)
                }
            }
            
            Spacer()
            
            VStack(alignment: .trailing) {
                if let exchange = stock.exchangeFullName {
                    Text(exchange)
                        .font(.subheadline)
                        .fontWeight(.semibold)
                        .foregroundStyle(.secondary)
                }
                if let currency = stock.currency {
                    BadgeItem(
                        text: currency,
                        color: .gray
                    )
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .contentShape(Rectangle())
    }
}
