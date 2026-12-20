import {
  Briefcase,
  Building2,
  Car,
  Film,
  GraduationCap,
  HeartPulse,
  Home,
  Laptop,
  MoreHorizontal,
  Plane,
  PlusCircle,
  Receipt,
  ShoppingBag,
  Tag,
  TrendingUp,
  Utensils,
  Wallet,
  Zap,
  Coffee,
  Gift,
} from 'lucide-react';

export const ICON_MAP = {
  Briefcase,
  Building2,
  Car,
  Film,
  GraduationCap,
  HeartPulse,
  Home,
  Laptop,
  MoreHorizontal,
  Plane,
  PlusCircle,
  Receipt,
  ShoppingBag,
  Tag,
  TrendingUp,
  Utensils,
  Wallet,
  Zap,
  Coffee,
  Gift,
};

export const ICON_NAMES = Object.keys(ICON_MAP);

export function CategoryIcon({ name, className = 'h-4 w-4', style }) {
  const Icon = ICON_MAP[name] || Tag;
  return <Icon className={className} style={style} />;
}
