import React, {FC} from 'react';


interface IProps{
    lat : number
    lng: number
}

const Marker: FC<IProps> = (props)=>{
  return (

        <img src = {require("../../assets/Marker.png")} alt = "Marker" style = {{height : "4vh" , width :"4vh"}}/>



  );
}

export default Marker;
  