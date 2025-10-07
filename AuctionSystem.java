package myAssignment;

import java.time.LocalDateTime;
import java.util.*;

// ---------------- Seller ----------------
class Seller {
    private int sellerId;
    private String name;
    private String email;

    public Seller(int sellerId, String name, String email) {
        this.sellerId = sellerId;
        this.name = name;
        this.email = email;
    }

    public int getSellerId() { return sellerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}

// ---------------- AuctionItem ----------------
class AuctionItem {
    private int itemId;
    private String name;
    private String description;
    private double basePrice;
    private Seller seller;

    public AuctionItem(int itemId, String name, String desc, double price, Seller seller) {
        this.itemId = itemId;
        this.name = name;
        this.description = desc;
        this.basePrice = price;
        this.seller = seller;
    }

    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }
    public Seller getSeller() { return seller; }
}

// ---------------- Bidder ----------------
class Bidder {
    private int bidderId;
    private String name;
    private String email;

    public Bidder(int id, String name, String email) {
        this.bidderId = id;
        this.name = name;
        this.email = email;
    }

    public int getBidderId() { return bidderId; }
    public String getName() { return name; }
}

// ---------------- Bid ----------------
class Bid {
    private int bidId;
    private Bidder bidder;
    private double amount;
    private LocalDateTime time;

    public Bid(int bidId, Bidder bidder, double amount, LocalDateTime time) {
        this.bidId = bidId;
        this.bidder = bidder;
        this.amount = amount;
        this.time = time;
    }

    public double getAmount() { return amount; }
    public Bidder getBidder() { return bidder; }
    public LocalDateTime getTime() { return time; }
}

// ---------------- Auction ----------------
class Auction {
    private int auctionId;
    private AuctionItem item;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<Bid> bids = new ArrayList<>();
    private Bid highestBid;

    public Auction(int auctionId, AuctionItem item, LocalDateTime start, LocalDateTime end) {
        this.auctionId = auctionId;
        this.item = item;
        this.startTime = start;
        this.endTime = end;
    }

    public int getAuctionId() { return auctionId; }
    public AuctionItem getItem() { return item; }

    public boolean placeBid(Bid bid) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(startTime) || now.isAfter(endTime)) {
            System.out.println("❌ Bid is outside the auction window!");
            return false;
        }
        if (highestBid == null || bid.getAmount() > highestBid.getAmount()) {
            bids.add(bid);
            highestBid = bid;
            System.out.println("✅ Bid placed successfully. Current highest bid: " + highestBid.getAmount());
            return true;
        } else {
            System.out.println("⚠️ Bid too low. Current highest: " + highestBid.getAmount());
            return false;
        }
    }

    public Bid closeAuction() {
        System.out.println("\n===== AUCTION CLOSED =====");
        System.out.println("Item: " + item.getName());
        if (highestBid != null) {
            System.out.println("🏆 Winner: " + highestBid.getBidder().getName() +
                               " | Final Price: " + highestBid.getAmount());
        } else {
            System.out.println("No bids were placed.");
        }
        System.out.println("===========================\n");
        return highestBid;
    }
}

// ---------------- Winner ----------------
class Winner {
    private Bid bid;

    public Winner(Bid bid) {
        this.bid = bid;
    }

    public Bid getBid() { return bid; }
}

// ---------------- Settlement ----------------
class Settlement {
    private Winner winner;
    private double amount;
    private LocalDateTime paymentDate;

    public Settlement(Winner winner) {
        this.winner = winner;
        this.amount = winner.getBid().getAmount();
        this.paymentDate = LocalDateTime.now();
    }

    public void printReceipt() {
        System.out.println("\n===== SETTLEMENT RECEIPT =====");
        System.out.println("Winner: " + winner.getBid().getBidder().getName());
        System.out.println("Amount Paid: " + amount);
        System.out.println("Payment Date: " + paymentDate);
        System.out.println("Item successfully transferred to winner.");
        System.out.println("===============================\n");
    }
}

// ---------------- AuctionSystem (Main) ----------------
public class AuctionSystem {
    private static List<Seller> sellers = new ArrayList<>();
    private static List<Bidder> bidders = new ArrayList<>();
    private static List<AuctionItem> items = new ArrayList<>();
    private static List<Auction> auctions = new ArrayList<>();
    private static int sellerId = 1, bidderId = 1, itemId = 1, auctionId = 1, bidId = 1;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while(true) {
            System.out.println("\n=== ONLINE AUCTION SYSTEM ===");
            System.out.println("1. Add Seller");
            System.out.println("2. Add Item");
            System.out.println("3. Create Auction");
            System.out.println("4. Register Bidder");
            System.out.println("5. Place Bid");
            System.out.println("6. Close Auction");
            System.out.println("7. Settle Payment");
            System.out.println("8. Display Auctions");
            System.out.println("9. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt(); sc.nextLine();

            switch(choice) {
                case 1:
                    System.out.print("Seller Name: "); String sName = sc.nextLine();
                    System.out.print("Seller Email: "); String sEmail = sc.nextLine();
                    sellers.add(new Seller(sellerId++, sName, sEmail));
                    System.out.println("✅ Seller added successfully!");
                    break;

                case 2:
                    System.out.print("Item Name: "); String iName = sc.nextLine();
                    System.out.print("Description: "); String desc = sc.nextLine();
                    System.out.print("Base Price: "); double price = sc.nextDouble(); sc.nextLine();
                    System.out.print("Seller ID: "); int sId = sc.nextInt(); sc.nextLine();
                    Seller seller = sellers.stream().filter(s -> s.getSellerId()==sId).findFirst().orElse(null);
                    if(seller!=null) {
                        items.add(new AuctionItem(itemId++, iName, desc, price, seller));
                        System.out.println("✅ Item added successfully!");
                    } else {
                        System.out.println("❌ Invalid Seller ID!");
                    }
                    break;

                case 3:
                    System.out.print("Item ID: "); int itId = sc.nextInt(); sc.nextLine();
                    System.out.print("Start Offset (hours): "); int startH = sc.nextInt();
                    System.out.print("End Offset (hours): "); int endH = sc.nextInt(); sc.nextLine();
                    AuctionItem item = items.stream().filter(i -> i.getItemId()==itId).findFirst().orElse(null);
                    if(item!=null) {
                        auctions.add(new Auction(auctionId++, item,
                            LocalDateTime.now().plusHours(startH),
                            LocalDateTime.now().plusHours(endH)));
                        System.out.println("✅ Auction created successfully!");
                    } else {
                        System.out.println("❌ Invalid Item ID!");
                    }
                    break;

                case 4:
                    System.out.print("Bidder Name: "); String bName = sc.nextLine();
                    System.out.print("Email: "); String bEmail = sc.nextLine();
                    bidders.add(new Bidder(bidderId++, bName, bEmail));
                    System.out.println("✅ Bidder registered successfully!");
                    break;

                case 5:
                    System.out.print("Auction ID: "); int aId = sc.nextInt();
                    System.out.print("Bidder ID: "); int bId = sc.nextInt();
                    System.out.print("Bid Amount: "); double amt = sc.nextDouble(); sc.nextLine();
                    Auction auc = auctions.stream().filter(a -> a.getAuctionId()==aId).findFirst().orElse(null);
                    Bidder bdr = bidders.stream().filter(b -> b.getBidderId()==bId).findFirst().orElse(null);
                    if(auc!=null && bdr!=null) auc.placeBid(new Bid(bidId++, bdr, amt, LocalDateTime.now()));
                    else System.out.println("❌ Invalid Auction or Bidder!");
                    break;

                case 6:
                    System.out.print("Auction ID: "); int aCloseId = sc.nextInt(); sc.nextLine();
                    Auction aClose = auctions.stream().filter(a -> a.getAuctionId()==aCloseId).findFirst().orElse(null);
                    if(aClose!=null) aClose.closeAuction();
                    else System.out.println("❌ Auction not found!");
                    break;

                case 7:
                    System.out.print("Auction ID: "); int aSettleId = sc.nextInt(); sc.nextLine();
                    Auction aSettle = auctions.stream().filter(a -> a.getAuctionId()==aSettleId).findFirst().orElse(null);
                    if(aSettle!=null) {
                        Bid winningBid = aSettle.closeAuction();
                        if(winningBid!=null) {
                            Settlement s = new Settlement(new Winner(winningBid));
                            s.printReceipt();
                        }
                    } else System.out.println("❌ Auction not found!");
                    break;

                case 8:
                    System.out.println("\n=== Current Auctions ===");
                    for(Auction a : auctions)
                        System.out.println("Auction ID: " + a.getAuctionId() +
                                           " | Item: " + a.getItem().getName());
                    break;

                case 9:
                    System.out.println("👋 Exiting system. Goodbye!");
                    System.exit(0);
            }
        }
    }
}
