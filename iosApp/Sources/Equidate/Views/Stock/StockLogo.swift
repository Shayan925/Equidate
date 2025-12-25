//
//  StockLogo.swift
//  Equidate
//

import SwiftUI
import Kingfisher
import Shared

struct StockLogo: View {
    let stock: Stock

    var body: some View {
        if let imageUrl = stock.imageUrl, let url = URL(string: imageUrl) {
            KFImage(url)
                .cacheOriginalImage()
                .placeholder { ProgressView() }
                .resizable()
                .scaledToFit()
                .padding(6)
        } else {
            Image(systemName: "building.2.crop.circle")
                .resizable()
                .scaledToFit()
                .padding(8)
                .foregroundStyle(.secondary)
        }
    }
}
