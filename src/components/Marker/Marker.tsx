import React, {FC} from 'react';
import {GoLocation} from 'react-icons/go';
import './Marker.css';

interface IProps{
    lat : number
    lng: number
}

const Marker: FC<IProps> = (props)=>{
  return (

        <GoLocation className = "marker"/>



  );
}

export default Marker;
  